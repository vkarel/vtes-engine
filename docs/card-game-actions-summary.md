# Card Game Actions Summary

Complete audit of all **4,212** card definitions across `vtes-engine/src/main/java/net/vekn/vtes/cards/StandardCards*.java`.

### Status Definitions

- **No Game Action (`1,822`)**: Crypt cards (Vampires & Imbued) without `.gameAction(...)`. They receive innate minion actions (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`) dynamically via `StandardGameActions`.

- **Finished (`123`)**: All declared `.gameAction(...)` entries have implemented evaluation, effect, modifier/reaction delta, combat effect, or referendum resolution logic.

- **Partial (`1`)**: Card declares card-level effect attributes (`Heart of the City`), while its `.gameAction(...)` entries lack `.resolveAction` / `.evaluate` logic to put it into play.

- **Unfinished (Stub) (`2,266`)**: Library cards whose `.gameAction(...)` blocks currently scaffold card type and eligibility/cost gating (`.assignable(...)`, `.usable(...)`, discipline/clan/cost checks) with no effect or resolution logic yet.


## 1. Overview by Source File

| File | Total | No `.gameAction` | Finished | Partial | Unfinished (Stub) |
|---|---:|---:|---:|---:|---:|
| [StandardCards.java](../vtes-engine/src/main/java/net/vekn/vtes/cards/StandardCards.java) | 0 | 0 | 0 | 0 | 0 |
| [StandardCardsActionModifiers.java](../vtes-engine/src/main/java/net/vekn/vtes/cards/StandardCardsActionModifiers.java) | 270 | 0 | 27 | 0 | 243 |
| [StandardCardsActions.java](../vtes-engine/src/main/java/net/vekn/vtes/cards/StandardCardsActions.java) | 457 | 0 | 13 | 1 | 443 |
| [StandardCardsAlliesAndRetainers.java](../vtes-engine/src/main/java/net/vekn/vtes/cards/StandardCardsAlliesAndRetainers.java) | 179 | 0 | 8 | 0 | 171 |
| [StandardCardsCombat.java](../vtes-engine/src/main/java/net/vekn/vtes/cards/StandardCardsCombat.java) | 374 | 0 | 7 | 0 | 367 |
| [StandardCardsEquipment.java](../vtes-engine/src/main/java/net/vekn/vtes/cards/StandardCardsEquipment.java) | 166 | 0 | 5 | 0 | 161 |
| [StandardCardsEventsAndOthers.java](../vtes-engine/src/main/java/net/vekn/vtes/cards/StandardCardsEventsAndOthers.java) | 57 | 0 | 0 | 0 | 57 |
| [StandardCardsImbued.java](../vtes-engine/src/main/java/net/vekn/vtes/cards/StandardCardsImbued.java) | 20 | 20 | 0 | 0 | 0 |
| [StandardCardsMasters.java](../vtes-engine/src/main/java/net/vekn/vtes/cards/StandardCardsMasters.java) | 536 | 0 | 33 | 0 | 503 |
| [StandardCardsPoliticalActions.java](../vtes-engine/src/main/java/net/vekn/vtes/cards/StandardCardsPoliticalActions.java) | 178 | 0 | 5 | 0 | 173 |
| [StandardCardsReactions.java](../vtes-engine/src/main/java/net/vekn/vtes/cards/StandardCardsReactions.java) | 173 | 0 | 25 | 0 | 148 |
| [StandardCardsVampiresGroup1.java](../vtes-engine/src/main/java/net/vekn/vtes/cards/StandardCardsVampiresGroup1.java) | 119 | 119 | 0 | 0 | 0 |
| [StandardCardsVampiresGroup2.java](../vtes-engine/src/main/java/net/vekn/vtes/cards/StandardCardsVampiresGroup2.java) | 403 | 403 | 0 | 0 | 0 |
| [StandardCardsVampiresGroup3.java](../vtes-engine/src/main/java/net/vekn/vtes/cards/StandardCardsVampiresGroup3.java) | 261 | 261 | 0 | 0 | 0 |
| [StandardCardsVampiresGroup4.java](../vtes-engine/src/main/java/net/vekn/vtes/cards/StandardCardsVampiresGroup4.java) | 416 | 416 | 0 | 0 | 0 |
| [StandardCardsVampiresGroup5.java](../vtes-engine/src/main/java/net/vekn/vtes/cards/StandardCardsVampiresGroup5.java) | 226 | 226 | 0 | 0 | 0 |
| [StandardCardsVampiresGroup6.java](../vtes-engine/src/main/java/net/vekn/vtes/cards/StandardCardsVampiresGroup6.java) | 317 | 317 | 0 | 0 | 0 |
| [StandardCardsVampiresGroup7.java](../vtes-engine/src/main/java/net/vekn/vtes/cards/StandardCardsVampiresGroup7.java) | 60 | 60 | 0 | 0 | 0 |
| **Total** | **4,212** | **1,822** | **123** | **1** | **2,266** |

## 2. Implemented Card Game Actions (`124` cards: `123` Finished, `1` Partial)


### Action Modifiers (27 Finished)

| ID | Card | Game Actions | Summary | Status |
|---|---|---:|---|---|
| `100016` | Acheron Vortex | 1 | `-1` intercept if blocking minion lacks `nec` and `obt` (Harbinger of Skulls). | Finished |
| `100031` | Aire of Elation | 2 | Costs 1 blood; limited bleed `+1` (`pre`) / `+2` (`PRE`), plus extra `+1` bleed if Toreador. | Finished |
| `102274` | Amici Noctis | 1 | Allocates votes/pool effects during referendum (`resolveAmiciNoctis`). | Finished |
| `100119` | Awe | 2 | Costs X blood in referendum; grants `X + 1` (`pre`) / `2X + 1` (`PRE`) votes. | Finished |
| `100157` | Bewitching Oration | 2 | `+2` (`pre`) / `+4` (`PRE`) votes in referendum. | Finished |
| `100236` | Bonding | 2 | Limited bleed `+1` (`dom`); `+1` bleed and `+1` stealth (`DOM`). | Finished |
| `100251` | Bribes | 1 | Acting player gains 1 pool on attach; resolves bribe vote tally after referendum. | Finished |
| `100324` | Changeling | 2 | Limited bleed `+1` (inf) or `+1` stealth (sup). | Finished |
| `100381` | Command of the Beast | 2 | `+1` bleed limited (`dom`) / `+1` bleed unlimited (`DOM`). | Finished |
| `100401` | Conditioning | 2 | Costs 1 blood; limited bleed `+2` (`dom`) / `+3` (`DOM`). | Finished |
| `100405` | Confusion | 2 | Limited bleed `+1` (`dem`); `+1` bleed and `+1` stealth (`DEM`). | Finished |
| `102316` | Dominant Personality | 2 | `-1` intercept on current block (`pot`/`pre`); forbids chosen ready vampire from blocking as action is announced (`POT`/`PRE`, Path of Power and the Inner Voice). | Finished |
| `100600` | Earth Control | 2 | Costs 1 blood; `+1` (`pro`) / `+2` (`PRO`) stealth. | Finished |
| `100617` | Elder Impersonation | 2 | Costs 1 blood; `+1` stealth (`obf`) / fails current block and forbids that minion from blocking again (`OBF`). | Finished |
| `100682` | Eyes of Chaos | 2 | Limited bleed `+1` (`dem`) / `+2` (`DEM`). | Finished |
| `102250` | Forced Confessional | 2 | Salubri: `-1` intercept on current block (`dom`) / fails current block and forbids that minion from blocking again (`DOM`). | Finished |
| `100765` | Foreshadowing Destruction | 2 | Limited bleed `+1` (`dom`) / conditional `+3` bleed if target pool `<= 9` (`DOM`). | Finished |
| `100769` | Forgotten Labyrinth | 2 | Costs 1 blood; `+2` (`obf`) / `+3` (`OBF`) stealth. | Finished |
| `101162` | Mantle of the Moon | 1 | Costs 4 blood; forbids all minions from blocking this action. | Finished |
| `102337` | Relentlessness | 2 | Costs 1 blood; `+1` stealth (inf) / fails current block and forbids that minion from blocking again (sup). | Finished |
| `101686` | Scalpel Tongue | 4 | Modifier or Reaction (inf/sup); costs 1 blood, targets a vampire who voted in the referendum (`resolveScalpelTongue`). | Finished |
| `101712` | Seduction | 2 | Forbids target younger ready vampire (`dom`) / any ready vampire (`DOM`) from blocking. | Finished |
| `101743` | Shadow Play | 2 | Costs 1 blood; `+1` (`obt`) / `+2` (`OBT`) stealth. | Finished |
| `101775` | Shroud of Night | 2 | `+1` stealth on non-bleed actions (`obt`) / any action (`OBT`). | Finished |
| `101818` | Soar | 1 | `+1` stealth. | Finished |
| `101978` | Threats | 2 | Limited bleed `+1` (`dom`) / `+2` (`DOM`). | Finished |
| `102131` | Voter Captivation | 2 | Post-passed-referendum: gains blood (`pre`) or splits blood/pool (`PRE`) from vote surplus (`resolveVoterCaptivation`). | Finished |

### Actions (13 Finished, 1 Partial)

| ID | Card | Game Actions | Summary | Status |
|---|---|---:|---|---|
| `100266` | Bum's Rush | 1 | Directed enter-combat action against another player's ready minion; carries over a 1-use press to continue combat. | Finished |
| `100390` | Computer Hacking | 1 | Directed `+1` bleed action. | Finished |
| `100640` | Enchant Kindred | 2 | Directed `+1` bleed (`pre`) or undirected `+1` stealth action putting 2 blood on a younger uncontrolled vampire (`PRE`). | Finished |
| `100768` | Forgery | 1 | Capacity 5+ vampire: directed bleed; if successful (`>= 1`), acting vampire gains 1 blood. | Finished |
| `100845` | Govern the Unaligned | 2 | Costs 1 blood: directed `+2` bleed (`dom`) or undirected `+1` stealth action putting 3 blood on a younger uncontrolled vampire (`DOM`). | Finished |
| `100904` | Heart of the City | 2 | Declares card-level `+1` (`pre`) / `+2` (`PRE`) `BLEED_AMOUNT` effect, but both `.gameAction(...)` entries have no `.resolveAction` / `.evaluate` logic to put it into play. | **Partial** |
| `100999` | Intimidation | 2 | Directed `+1` (`pre`) / `+2` (`PRE`) bleed action. | Finished |
| `101055` | Kindred Spirits | 2 | Directed bleed targeting any opponent (`+0` `dem` / `+1` `DEM`); if successful, acting player gains 1 pool. | Finished |
| `101089` | Legal Manipulations | 2 | Costs 1 blood: directed `+2` bleed (`pre`); on `PRE`, acting player also gains 1 pool if bleed succeeds. | Finished |
| `101193` | Media Influence | 2 | Costs 1 blood: directed `+2` bleed (`pre`), or undirected action giving 1 blood to each of controller's ready unlocked vampires (`PRE`). | Finished |
| `101513` | Public Trust | 2 | Costs 1 blood: directed `+2` bleed (`pre`); on `PRE`, also adds 1 blood to a target uncontrolled vampire if bleed succeeds. | Finished |
| `101698` | Scouting Mission | 2 | Directed `+1` bleed (inf) or undirected `+1` stealth action putting 2 blood on a younger uncontrolled vampire (sup). | Finished |
| `101819` | Social Charm | 2 | Directed `+1` bleed (`pre`); on `PRE`, acting player gains 1 pool if bleed succeeds. | Finished |
| `101972` | Thing | 1 | Gangrel: undirected `+1` stealth action putting 2 blood on an uncontrolled Gangrel vampire. | Finished |

### Allies & Retainers (8 Finished)

| ID | Card | Game Actions | Summary | Status |
|---|---|---:|---|---|
| `100338` | Childling Muse | 1 | Malkavian: `+1` stealth employ (1 pool, 1 life); grants `+1` bleed to Malkavian host. | Finished |
| `100484` | D'habi Revenant | 1 | Baali: `+1` stealth employ (2 life); grants `+1` bleed to Baali host. | Finished |
| `101015` | J. S. Simmons, Esq. | 1 | Unique: `+1` stealth employ (1 life); grants `+1` bleed to host. | Finished |
| `101249` | Mr. Winthrop | 1 | Unique: `+1` stealth employ (1 life); grants `+1` intercept to host. | Finished |
| `101254` | Murder of Crows | 2 | Costs 1 blood: `+1` stealth employ with 1 life (`ani`) / 2 life (`ANI`); deals 1 normal retainer damage packet on strike resolution. | Finished |
| `101550` | Raven Spy | 2 | Costs 1 blood: `+1` stealth employ with 1 life (`ani`) / 2 life (`ANI`); grants `+1` intercept to host. | Finished |
| `101628` | Revenant | 1 | Tzimisce, costs 1 blood: `+1` stealth employ (2 life); grants `+1` intercept to host. | Finished |
| `101943` | Tasha Morgan | 1 | Unique: `+1` stealth employ (1 life); grants `+1` bleed to host. | Finished |

### Combat (7 Finished)

| ID | Card | Game Actions | Summary | Status |
|---|---|---:|---|---|
| `100227` | Blur | 2 | Costs 1 blood; grants `+1` (`cel`) / `+2` (`CEL`) additional strikes this round. | Finished |
| `100567` | Dodge | 1 | Strike: Dodge (1 use). | Finished |
| `100959` | Immortal Grapple | 2 | Before strikes at close range: forbids non-hand strikes (`pot`); also grants once-per-round press to continue (`POT`). | Finished |
| `101144` | Majesty | 2 | Costs 1 blood; Strike: Combat Ends (`pre`), plus unlocks striker (`PRE`). | Finished |
| `101792` | Skin of Steel | 2 | Costs 1 blood during damage resolution: prevents 2 normal/aggravated damage (`for`); also grants once-per-round press to continue (`FOR`). | Finished |
| `101945` | Taste of Vitae | 1 | End of round: vampire gains blood (capped) equal to blood lost to damage by opposing minion this round. | Finished |
| `101993` | Torn Signpost | 2 | `+1` (`pot`) / `+2` (`POT`) strength for combat. | Finished |

### Equipment (5 Finished)

| ID | Card | Game Actions | Summary | Status |
|---|---|---:|---|---|
| `100001` | .44 Magnum | 1 | `+1` stealth equip (2 pool); ranged weapon strike dealing 2 normal damage at close/long + once-per-combat maneuver. | Finished |
| `100003` | Aaron's Feeding Razor | 1 | Unique: `+1` stealth equip (1 pool); `+1` hunt amount. | Finished |
| `100657` | Erebus Mask | 1 | Harbinger of Skulls, unique: `+1` stealth equip (1 pool); `+1` stealth for Harbinger of Skulls host. | Finished |
| `101073` | Laptop Computer | 1 | `+1` stealth equip (1 pool, max 1 per minion); `+1` bleed. | Finished |
| `101856` | Sport Bike | 1 | `+1` stealth equip (1 pool, max 1 per minion); `+1` intercept. | Finished |

### Masters (33 Finished)

| ID | Card | Game Actions | Summary | Status |
|---|---|---:|---|---|
| `100009` | Abombwe | 1 | `StandardGameActions.disciplineMaster("abo")`: attaches in play to a controlled vampire to grant/upgrade Abombwe. | Finished |
| `100070` | Animalism | 1 | `StandardGameActions.disciplineMaster("ani")`: attaches in play to a controlled vampire to grant/upgrade Animalism. | Finished |
| `100104` | Ascendance | 1 | Master phase: player gains 1 pool and discards card. | Finished |
| `100114` | Auspex | 1 | `StandardGameActions.disciplineMaster("aus")`: attaches in play to a controlled vampire to grant/upgrade Auspex. | Finished |
| `100154` | Bestial Visage | 1 | Attaches in play to a Gangrel antitribu vampire (`-1` stealth). | Finished |
| `100312` | Celerity | 1 | `StandardGameActions.disciplineMaster("cel")`: attaches in play to a controlled vampire to grant/upgrade Celerity. | Finished |
| `100342` | Chimerstry | 1 | `StandardGameActions.disciplineMaster("chi")`: attaches in play to a controlled vampire to grant/upgrade Chimerstry. | Finished |
| `100521` | Dementation | 1 | `StandardGameActions.disciplineMaster("dem")`: attaches in play to a controlled vampire to grant/upgrade Dementation. | Finished |
| `100545` | Direct Intervention | 1 | Out-of-turn cancel window: pays 1 pool, cancels parent action/card, discards card. | Finished |
| `100572` | Dominate | 1 | `StandardGameActions.disciplineMaster("dom")`: attaches in play to a controlled vampire to grant/upgrade Dominate. | Finished |
| `100616` | Effective Management | 1 | Master phase: draws 1 crypt card and discards card. | Finished |
| `100620` | Elder Library | 1 | Unique: pays 1 pool, puts in play on player (`+1` hand size). | Finished |
| `100774` | Fortitude | 1 | `StandardGameActions.disciplineMaster("for")`: attaches in play to a controlled vampire to grant/upgrade Fortitude. | Finished |
| `100804` | Gangrel Atavism | 1 | Attaches in play to a Gangrel vampire (`-1` bleed). | Finished |
| `101149` | Maleficia | 1 | `StandardGameActions.disciplineMaster("mal")`: attaches in play to a controlled vampire to grant/upgrade Maleficia. | Finished |
| `101217` | Minion Tap | 1 | Moves chosen amount of blood from a controlled ready/torpor vampire to controller's pool. | Finished |
| `101225` | Misdirection | 1 | Pays 1 pool to lock a target ready unlocked minion. | Finished |
| `101267` | Necromancy | 1 | `StandardGameActions.disciplineMaster("nec")`: attaches in play to a controlled vampire to grant/upgrade Necromancy. | Finished |
| `101310` | Obfuscate | 1 | `StandardGameActions.disciplineMaster("obf")`: attaches in play to a controlled vampire to grant/upgrade Obfuscate. | Finished |
| `102277` | Oblivion | 1 | `StandardGameActions.disciplineMaster("obl")`: attaches in play to a controlled vampire to grant/upgrade Oblivion. | Finished |
| `101312` | Obtenebration | 1 | `StandardGameActions.disciplineMaster("obt")`: attaches in play to a controlled vampire to grant/upgrade Obtenebration. | Finished |
| `101424` | Potence | 1 | `StandardGameActions.disciplineMaster("pot")`: attaches in play to a controlled vampire to grant/upgrade Potence. | Finished |
| `101480` | Presence | 1 | `StandardGameActions.disciplineMaster("pre")`: attaches in play to a controlled vampire to grant/upgrade Presence. | Finished |
| `101498` | Protean | 1 | `StandardGameActions.disciplineMaster("pro")`: attaches in play to a controlled vampire to grant/upgrade Protean. | Finished |
| `101534` | Quietus | 1 | `StandardGameActions.disciplineMaster("qui")`: attaches in play to a controlled vampire to grant/upgrade Quietus. | Finished |
| `101728` | Serpentis | 1 | `StandardGameActions.disciplineMaster("ser")`: attaches in play to a controlled vampire to grant/upgrade Serpentis. | Finished |
| `101780` | Sight Beyond Sight | 1 | Salubri, unique: attaches in play to a controlled Salubri (`+1` intercept). | Finished |
| `101884` | Striga | 1 | `StandardGameActions.disciplineMaster("str")`: attaches in play to a controlled vampire to grant/upgrade Striga. | Finished |
| `101896` | Sudden Reversal | 1 | `StandardGameActions.suddenReversal()`: cancels a played Master card in the cancel window. | Finished |
| `101965` | Thaumaturgy | 1 | `StandardGameActions.disciplineMaster("tha")`: attaches in play to a controlled vampire to grant/upgrade Thaumaturgy. | Finished |
| `102023` | Tribute to the Master | 1 | Moves 1 blood from each of controller's ready vampires (with `>= 1` blood) to pool. | Finished |
| `102116` | Vicissitude | 1 | `StandardGameActions.disciplineMaster("vic")`: attaches in play to a controlled vampire to grant/upgrade Vicissitude. | Finished |
| `102207` | Zillah's Valley | 1 | Pays 5 pool to add 4 blood to a controlled uncontrolled vampire of capacity 8+. | Finished |

### Political Actions (5 Finished)

| ID | Card | Game Actions | Summary | Status |
|---|---|---:|---|---|
| `100065` | Ancilla Empowerment | 1 | Referendum: calls vote and resolves `resolveAncillaEmpowerment` if passed. | Finished |
| `100131` | Banishment | 1 | Referendum targeting a younger ready vampire; resolves `resolveBanishment` if passed. | Finished |
| `100414` | Conservative Agitation | 1 | Referendum allocating pool burn across players; resolves `resolvePoolBurnAllocations` if passed. | Finished |
| `101056` | Kine Resources Contested | 1 | Referendum allocating 4 pool burn (max 2 per player); resolves `resolvePoolBurnAllocations` if passed. | Finished |
| `101353` | Parity Shift | 1 | Referendum targeting a player with more pool and allocating pool shifts; resolves `resolveParityShift` if passed. | Finished |

### Reactions (25 Finished)

| ID | Card | Game Actions | Summary | Status |
|---|---|---:|---|---|
| `100132` | Banner of Neutrality | 1 | `-1` bleed. | Finished |
| `100518` | Deflection | 2 | Costs 1 blood: redirects bleed to another player, locking reactor (`dom`) or without locking (`DOM`). | Finished |
| `100519` | Delaying Tactics | 1 | Costs 1 blood during referendum polling: cancels the current referendum. | Finished |
| `100598` | Eagle's Sight | 2 | `+1` intercept (`aus`) or allows blocking ignoring blocking restrictions (`AUS`). | Finished |
| `100644` | Enhanced Senses | 2 | `+1` (`aus`) / `+2` (`AUS`) intercept. | Finished |
| `100694` | Falcon's Eye | 3 | 3 modes: 1 blood `+1` intercept / free `+1` intercept / cross-table block ignoring blocking restrictions. | Finished |
| `100760` | Forced Awakening | 1 | Wakes locked vampire to react; costs 1 blood on resolution if block/action resolves. | Finished |
| `101259` | My Enemy's Enemy | 2 | `+1` intercept (`aus`) or redirects bleed to predator's predator (`AUS`). | Finished |
| `101321` | On the Qui Vive | 1 | Wakes locked vampire to react. | Finished |
| `102230` | Organized Resistance | 2 | Anarch: `+1` intercept for a blocking Anarch, or unlocks an Anarch to block with `+1` intercept. | Finished |
| `101374` | Patrol | 1 | `+1` intercept. | Finished |
| `101501` | Protection Racket | 1 | Anarch: `+1` intercept, plus another `+1` intercept if acting minion is titled. | Finished |
| `101578` | Redirection | 2 | Redirects bleed (locking reactor) from a younger vampire (`dom`) or any vampire (`DOM`). | Finished |
| `101651` | Rooftop Shadow | 2 | Costs 1 blood: `+1` intercept vs acting minion without `cel` (`cel`) or without `CEL` (`CEL`). | Finished |
| `101706` | Second Tradition: Domain | 2 | Prince/Justicar: `+2` intercept, or pays 1 blood to unlock and attempt block with `+2` intercept. | Finished |
| `101850` | Spirit's Touch | 2 | `+1` intercept (`aus`); on `AUS`, also carries over a 1-use maneuver if the action is blocked. | Finished |
| `101864` | Steadfastness | 2 | `+1` intercept or `-1` bleed. | Finished |
| `101948` | Telepathic Counter | 2 | `-1` (`aus`) / `-2` (`AUS`) bleed. | Finished |
| `101949` | Telepathic Misdirection | 2 | Costs 1 blood: `+1` intercept (`aus`) or redirects bleed locking reactor (`AUS`). | Finished |
| `102216` | The Warrens | 1 | Nosferatu, costs 1 blood, directed at controller: `+2` intercept (`+3` if reactor is titled). | Finished |
| `102000` | Tourette's Voice | 3 | `+1` intercept (self, controlled blocking minion, or any blocking minion across 3 modes). | Finished |
| `102043` | Truth in Ink | 1 | `-2` bleed. | Finished |
| `102105` | Venetian Conference | 1 | Costs 1 blood: `+2` intercept. | Finished |
| `102137` | Wake with Evening's Freshness | 1 | Wakes locked vampire to react. | Finished |
| `102154` | Watch Commander | 1 | `+1` intercept. | Finished |

## 3. Unfinished / Stub Card Game Actions (`2,266` library cards)

These cards declare one or more `.gameAction(...)` builders that scaffold type and eligibility gating only (no `.evaluate`, `.resolveAction`, `.delta`, `.onAttach`, `.combat`, or `.resolvePassed` logic yet).


<details>
<summary>Action Modifiers — 243 unfinished cards (source: StandardCardsActionModifiers.java)</summary>

Source: [StandardCardsActionModifiers.java](../vtes-engine/src/main/java/net/vekn/vtes/cards/StandardCardsActionModifiers.java)

| ID | Card | Type | Actions | Current Behavior | Status |
|---|---|---|---:|---|---|
| `102308` | Absolute Tyranny | Action Modifier / Reaction | 4 | Scaffolded eligibility gating (type: `modifier/reaction`, disciplines: `pot pre`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100022` | Adhocracy | Action Modifier | 3 | Scaffolded eligibility gating (type: `modifier`, disciplines: `ani chi pot`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100034` | Akunanse Kholo | Action Modifier / Reaction | 2 | Scaffolded eligibility gating (type: `modifier/reaction`, clan: `Akunanse`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100036` | Alacrity | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `cel`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100062` | Ancestor's Insight | Action Modifier / Reaction | 2 | Scaffolded eligibility gating (type: `reaction/modifier`, disciplines: `aus`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100069` | Animal Magnetism | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `ani obf`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100078` | Approximation of Loyalty | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `pre`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100102` | As the Crow | Action Modifier | 1 | Scaffolded eligibility gating (type: `modifier`, disciplines: `fli`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100111` | Aura Absorption | Action Modifier / Reaction | 3 | Scaffolded eligibility gating (type: `reaction/modifier`, disciplines: `myt aus`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100112` | Aura of Invincibility | Action Modifier | 1 | Scaffolded eligibility gating (type: `modifier`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100144` | Bear-Baiting | Action Modifier | 1 | Scaffolded eligibility gating (type: `modifier`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100146` | Beast Meld | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `ani pro`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100174` | Blade Clot | Action Modifier / Combat | 2 | Scaffolded eligibility gating (type: `modifier`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100177` | Blanket of Night | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `obt`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100193` | Blood Awakening | Action Modifier / Reaction | 2 | Scaffolded eligibility gating (type: `reaction/modifier`, disciplines: `qui`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100195` | Blood Brother Ambush | Action Modifier | 1 | Scaffolded eligibility gating (type: `modifier`, clan: `Brujah antitribu`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100249` | Breath of Thanatos | Action Modifier / Combat | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `nec`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100270` | Burning Touch | Action Modifier / Combat | 3 | Scaffolded eligibility gating (type: `modifier`, disciplines: `val tha`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100274` | Business Pressure | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `pre`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100279` | Call of the Hungry Dead | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `nec`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100323` | Change of Target | Action Modifier | 1 | Scaffolded eligibility gating (type: `modifier`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100337` | Cheval de Bataille | Action Modifier | 1 | Scaffolded eligibility gating (type: `modifier`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100350` | Circumspect Revelation | Action Modifier | 1 | Scaffolded eligibility gating (type: `modifier`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100352` | Claiming the Body | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `san`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100354` | Clan Loyalty | Action Modifier | 1 | Scaffolded eligibility gating (type: `modifier`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100362` | Cloak the Gathering | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `obf`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100364` | Closed Session | Action Modifier | 1 | Scaffolded eligibility gating (type: `modifier`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100380` | Command | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `dom`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100412` | Conscripted Statue | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `vis`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102288` | Consign to Oblivion | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `obl`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100433` | Council of Seraphim | Action Modifier | 1 | Scaffolded eligibility gating (type: `modifier`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100446` | CrimethInc. | Action Modifier | 3 | Scaffolded eligibility gating (type: `modifier`, disciplines: `pro qui tha`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100450` | Crocodile's Tongue | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `aus`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100478` | Cryptic Rider | Action Modifier | 1 | Scaffolded eligibility gating (type: `modifier`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100492` | Daring the Dawn | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `for`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100501` | Dawn Operation | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `for`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100502` | Day Operation | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `for`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100513` | Deed the Heart's Desire | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `qui`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100524` | Deny | Action Modifier / Combat | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `dem`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100540` | Devil-Channel: Throat | Action Modifier | 3 | Scaffolded eligibility gating (type: `reaction/modifier`, disciplines: `abo`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100544` | Din of the Damned | Action Modifier | 1 | Scaffolded eligibility gating (type: `modifier`, clan: `Harbinger of Skulls`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100547` | Dirty Little Secrets | Action Modifier | 1 | Scaffolded eligibility gating (type: `modifier`, clan: `Nosferatu antitribu`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100550` | Disarming Presence | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `pre`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100565` | Divine Image | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `ser`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100571` | Domain of Evernight | Action Modifier | 3 | Scaffolded eligibility gating (type: `modifier`, disciplines: `tem obf`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100584` | Draught of the Soul | Action Modifier / Combat | 6 | Scaffolded eligibility gating (type: `modifier`, disciplines: `aus qui`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100595` | Dusk Work | Action Modifier | 1 | Scaffolded eligibility gating (type: `modifier`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100608` | Echo of Harmonies | Action Modifier | 3 | Scaffolded eligibility gating (type: `modifier`, disciplines: `mel pre`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100613` | Edge of the World | Action Modifier | 1 | Scaffolded eligibility gating (type: `modifier`, clan: `Guruhi`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100638` | Emissary | Action Modifier | 1 | Scaffolded eligibility gating (type: `modifier`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100639` | Empowering the Puppet King | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `dom`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102221` | Enchanting Gaze | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `pre pro`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100645` | Enkil Cog | Action Modifier | 1 | Scaffolded eligibility gating (type: `modifier`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100649` | Ensemble | Action Modifier | 1 | Scaffolded eligibility gating (type: `modifier`, clan: `Daughter of Cacophony`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100664` | Esteem | Action Modifier | 1 | Scaffolded eligibility gating (type: `modifier`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100670` | Excellent Thirst | Action Modifier | 1 | Scaffolded eligibility gating (type: `modifier`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100686` | Eyes of the Serpent | Action Modifier / Combat | 4 | Scaffolded eligibility gating (type: `modifier`, disciplines: `ser`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100687` | Faceless Night | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `obf`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100689` | Fae Contortion | Action Modifier / Combat | 4 | Scaffolded eligibility gating (type: `reaction/modifier`, disciplines: `myt obt`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100697` | False Resonance | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `chi`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100707` | Fata Morgana | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `chi`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102321` | Fever Pitch | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `for pre`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100756` | Follow the Alpha | Action Modifier | 1 | Scaffolded eligibility gating (type: `modifier`, clan: `Gangrel antitribu`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100758` | Force of Personality | Action Modifier / Combat | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `pre`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100761` | Forced March | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `cel for`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100767` | Forger's Hammer | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `pot`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102223` | Form of the Bat | Action Modifier / Reaction | 2 | Scaffolded eligibility gating (type: `modifier/reaction`, disciplines: `pro`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102224` | Form of the Cobra | Action Modifier / Combat | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `pro`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100773` | Form of the Serpent | Action Modifier / Combat | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `ser`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100788` | Freak Drive | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `for`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100802` | Gang Tactics | Action Modifier | 1 | Scaffolded eligibility gating (type: `modifier`, clan: `Nosferatu antitribu`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100820` | Ghouled | Action Modifier | 1 | Scaffolded eligibility gating (type: `modifier`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100825` | Gift of Bellona | Action Modifier | 3 | Scaffolded eligibility gating (type: `modifier`, disciplines: `val aus`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100828` | Gift of Sleep | Action Modifier / Reaction | 4 | Scaffolded eligibility gating (type: `modifier/reaction`, disciplines: `obe obf`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102325` | Gifts From Hereafter | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `dom obl`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102355` | Go-getter | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `obf`, clan: `Ravnos`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100874` | Guruhi Kholo | Action Modifier / Reaction | 2 | Scaffolded eligibility gating (type: `modifier/reaction`, clan: `Guruhi`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100877` | Hag's Wrinkles | Action Modifier | 3 | Scaffolded eligibility gating (type: `modifier`, disciplines: `thn obf`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100878` | Hall of Hades' Court | Action Modifier / Reaction | 5 | Scaffolded eligibility gating (type: `modifier/reaction`, disciplines: `tem dom`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100899` | Hay Ride | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `san`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100905` | Heart's Desire | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `aus chi`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102328` | Hedonism | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `for pre`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100916` | Hidden Lurker | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `obf`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100921` | Hide the Mind | Action Modifier / Combat | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `obf`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100924` | High Aye | Action Modifier | 1 | Scaffolded eligibility gating (type: `modifier`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100927` | High Orun | Action Modifier / Reaction | 2 | Scaffolded eligibility gating (type: `modifier/reaction`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100936` | Horrific Countenance | Action Modifier | 1 | Scaffolded eligibility gating (type: `modifier`, disciplines: `pro`, bloodCost: `4`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100947` | I am Legion | Action Modifier | 3 | Scaffolded eligibility gating (type: `modifier`, disciplines: `dai obf`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100950` | Igoli's Loyalty | Action Modifier | 1 | Scaffolded eligibility gating (type: `modifier`, clan: `Ishtarri`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100974` | Inevitability of the Void | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `aus nec`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100987` | Innocent Bystander | Action Modifier | 1 | Scaffolded eligibility gating (type: `modifier`, clan: `Ventrue antitribu`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100992` | Inspire Greatness | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `pot pre`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100994` | Instantaneous Transformation | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `cel pro`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101001` | Into Thin Air | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `obf`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102251` | Invigorate | Action Modifier | 3 | Scaffolded eligibility gating (type: `modifier`, disciplines: `ani dom pro`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101008` | Iron Glare | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `pot pre`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101011` | Ishtarri Kholo | Action Modifier / Reaction | 2 | Scaffolded eligibility gating (type: `modifier/reaction`, clan: `Ishtarri`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101051` | Kindred Manipulation | Action Modifier | 1 | Scaffolded eligibility gating (type: `modifier`, clan: `Ventrue antitribu`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101064` | Knotted Cord | Action Modifier / Reaction | 2 | Scaffolded eligibility gating (type: `modifier/reaction`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101075` | Lay Low | Action Modifier / Combat | 2 | Scaffolded eligibility gating (type: `modifier`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101098` | Leverage | Action Modifier | 1 | Scaffolded eligibility gating (type: `modifier`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101116` | Lobotomy | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `vic`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101122` | Loose Cannon | Action Modifier | 3 | Scaffolded eligibility gating (type: `modifier`, disciplines: `dem tha vic`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101125` | Lost in Crowds | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `obf`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102273` | Loup | Action Modifier | 1 | Scaffolded eligibility gating (type: `modifier`, clan: `Toreador`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101141` | Madrigal | Action Modifier / Reaction | 5 | Scaffolded eligibility gating (type: `reaction/modifier`, disciplines: `mel pre`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102331` | Magnetic Authority | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `dom pot`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101146` | Make an Example | Action Modifier | 1 | Scaffolded eligibility gating (type: `modifier`, clan: `Guruhi`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101159` | Malleable Visage | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `vic`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101169` | Marked Path | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `obf`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101177` | Masca | Action Modifier | 3 | Scaffolded eligibility gating (type: `modifier`, disciplines: `str obf`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101179` | Mask of a Thousand Faces | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `obf`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101186` | Massassi's Honor | Action Modifier | 1 | Scaffolded eligibility gating (type: `modifier`, clan: `Osebo`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101199` | Memory Rift | Action Modifier | 7 | Scaffolded eligibility gating (type: `modifier`, disciplines: `dem obf pre`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101216` | Mind Tricks | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `dem`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101214` | Mind of the Wilds | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `ani aus`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101222` | Mirror Image | Action Modifier / Combat | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `chi`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101223` | Mirror Walk | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `tha`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101224` | Mirror's Visage | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `chi`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101230` | Mob Rule | Action Modifier / Reaction | 2 | Scaffolded eligibility gating (type: `modifier/reaction`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101234` | Mole's Tunneling | Action Modifier | 3 | Scaffolded eligibility gating (type: `modifier`, disciplines: `spi ani`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101236` | Momentary Delay | Action Modifier | 1 | Scaffolded eligibility gating (type: `modifier`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101239` | Monkey Wrench | Action Modifier | 1 | Scaffolded eligibility gating (type: `modifier`, bloodCost: `X`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101245` | Mouthpiece | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `dom`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101256` | Murmur of the False Will | Action Modifier / Reaction | 2 | Scaffolded eligibility gating (type: `modifier/reaction`, disciplines: `dom`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101276` | Neutral Guard | Action Modifier | 3 | Scaffolded eligibility gating (type: `modifier`, disciplines: `obe for`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101282` | Ni Dieu ni Ma\u00eetre | Action Modifier | 7 | Scaffolded eligibility gating (type: `modifier`, disciplines: `ani for vic`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101286` | Nightshades | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `obt`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101290` | No Confidence | Action Modifier | 1 | Scaffolded eligibility gating (type: `modifier`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101304` | Notorious Brutality | Action Modifier | 1 | Scaffolded eligibility gating (type: `modifier`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102255` | Obedient Flesh | Action Modifier / Combat | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `dom pro`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101313` | Occlusion | Action Modifier / Combat | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `chi`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101318` | Old Friends | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `obf`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102278` | Ominous Chorus | Action Modifier / Reaction | 2 | Scaffolded eligibility gating (type: `modifier/reaction`, clan: `Lasombra`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101332` | Osebo Kholo | Action Modifier / Reaction | 2 | Scaffolded eligibility gating (type: `modifier/reaction`, clan: `Osebo`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102300` | Paths in Two Worlds | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `obl`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101378` | Patterns in the Chaos | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `dem`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101382` | Penitent Resilience | Action Modifier / Combat | 3 | Scaffolded eligibility gating (type: `modifier`, disciplines: `for obe`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101386` | Perfect Clarity | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `tha`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101387` | Perfect Paragon | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `pre`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101389` | Permanency | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `chi`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101397` | Phantom Speaker | Action Modifier | 3 | Scaffolded eligibility gating (type: `modifier`, disciplines: `mel chi`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101402` | Plasmic Form | Action Modifier / Combat | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `vic`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101405` | Pocket Out of Time | Action Modifier | 3 | Scaffolded eligibility gating (type: `modifier`, disciplines: `tem obt`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101429` | Power of One | Action Modifier | 3 | Scaffolded eligibility gating (type: `modifier`, disciplines: `obt pot pre`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101478` | Predator's Mastery | Action Modifier | 3 | Scaffolded eligibility gating (type: `reaction/modifier`, disciplines: `abo`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101479` | Predator's Transformation | Action Modifier / Combat | 4 | Scaffolded eligibility gating (type: `reaction/modifier`, disciplines: `abo`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101490` | Private Audience | Action Modifier | 1 | Scaffolded eligibility gating (type: `modifier`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101494` | Promise of 1528 | Action Modifier / Reaction | 2 | Scaffolded eligibility gating (type: `modifier/reaction`, clan: `Giovanni`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101496` | Propaganda of the Deed | Action Modifier | 1 | Scaffolded eligibility gating (type: `modifier`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101503` | Provision of the Silsila | Action Modifier / Reaction | 2 | Scaffolded eligibility gating (type: `modifier/reaction`, clan: `Banu Haqim`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101505` | Psalm of the Damned | Action Modifier | 3 | Scaffolded eligibility gating (type: `modifier`, disciplines: `mal pre`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101511` | Psychomachia | Action Modifier | 3 | Scaffolded eligibility gating (type: `modifier`, disciplines: `dai pre`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101533` | Quicksilver Contemplation | Action Modifier / Reaction | 5 | Scaffolded eligibility gating (type: `reaction/modifier`, disciplines: `aus tem`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101540` | Random Patterns | Action Modifier / Reaction | 2 | Scaffolded eligibility gating (type: `reaction/modifier`, disciplines: `aus dem`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101541` | Rant! | Action Modifier | 1 | Scaffolded eligibility gating (type: `modifier`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101542` | Rapid Change | Action Modifier / Combat | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `pro`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101565` | Rebirth | Action Modifier | 1 | Scaffolded eligibility gating (type: `modifier`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101572` | Recurring Contemplation | Action Modifier | 3 | Scaffolded eligibility gating (type: `modifier`, disciplines: `tem pre`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101573` | Red Herring | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `chi`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101606` | Repulsion | Action Modifier | 3 | Scaffolded eligibility gating (type: `modifier`, disciplines: `obe pre`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101610` | Resist Earth's Grasp | Action Modifier / Combat | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `cel`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101622` | Revelation of Desire | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `ser`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102233` | Revelation of the Serpent | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `pre pro`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101642` | Ritual of the Bitter Rose | Action Modifier / Combat | 2 | Scaffolded eligibility gating (type: `modifier`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101673` | Safe Passage | Action Modifier | 3 | Scaffolded eligibility gating (type: `modifier`, disciplines: `obe for`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101692` | Scorn of Adonis | Action Modifier | 1 | Scaffolded eligibility gating (type: `modifier`, clan: `Toreador`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101702` | Scrying of Secrets | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `aus`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102338` | Seeds of Terror | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `obf pre`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101718` | Sense the Sin | Action Modifier / Reaction | 3 | Scaffolded eligibility gating (type: `reaction/modifier`, disciplines: `dai aus`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101724` | Seraph's Second | Action Modifier | 1 | Scaffolded eligibility gating (type: `modifier`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101725` | Serenading the Kami | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `tha`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101736` | Shadow Boxing | Action Modifier / Combat | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `obf pot`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102280` | Shadow Cast | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `obl`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102281` | Shadow Cloak | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `obl`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101764` | Shell Game | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `san`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101773` | Shroud Mastery | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `nec`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101774` | Shroud of Absence | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `dom obt`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101776` | Shroudsight | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `nec`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101786` | Siren's Lure | Action Modifier | 3 | Scaffolded eligibility gating (type: `modifier`, disciplines: `mel cel`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101794` | Skin of the Chameleon | Action Modifier | 3 | Scaffolded eligibility gating (type: `modifier`, disciplines: `vis tha`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101797` | Slake the Thirst | Action Modifier / Combat | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `san`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101804` | Sleep Unseen | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `obf`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101813` | Smoke and Mirrors | Action Modifier | 3 | Scaffolded eligibility gating (type: `modifier`, disciplines: `chi obf obt`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101836` | Soul Stealing | Action Modifier / Combat | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `nec`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101843` | Spectral Divination | Action Modifier / Reaction | 2 | Scaffolded eligibility gating (type: `modifier/reaction`, disciplines: `nec`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101854` | Spoils of War | Action Modifier | 1 | Scaffolded eligibility gating (type: `modifier`, clan: `Brujah antitribu`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101857` | Spying Mission | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `obf`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101858` | Squirrel Balance | Action Modifier | 3 | Scaffolded eligibility gating (type: `modifier`, disciplines: `spi cel`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101867` | Stealth Ritus | Action Modifier | 1 | Scaffolded eligibility gating (type: `modifier`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101870` | Stiff Contempt | Action Modifier | 1 | Scaffolded eligibility gating (type: `modifier`, clan: `Samedi`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101875` | Stone Travel | Action Modifier | 3 | Scaffolded eligibility gating (type: `modifier`, disciplines: `myt obt`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101880` | Strange Day | Action Modifier | 1 | Scaffolded eligibility gating (type: `modifier`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102282` | Stygian Shroud | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `obl`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102341` | Subversion | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `cel pre`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101894` | Succulent Vitae | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `qui`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101907` | Suppressing Fire | Action Modifier | 1 | Scaffolded eligibility gating (type: `modifier`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101913` | Swallowed by the Night | Action Modifier / Combat | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `obf`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102342` | Swift Cover | Action Modifier / Combat | 4 | Scaffolded eligibility gating (type: `modifier`, disciplines: `cel obf`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101916` | Swiftness of the Stag | Action Modifier / Combat | 3 | Scaffolded eligibility gating (type: `modifier`, disciplines: `spi cel`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101925` | Tainted Spring | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `ani`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101928` | Taking the Skin: Minion | Action Modifier / Combat | 3 | Scaffolded eligibility gating (type: `reaction/modifier`, disciplines: `abo`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101935` | Tangle Atropos' Hand | Action Modifier | 3 | Scaffolded eligibility gating (type: `modifier`, disciplines: `tem pot`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101951` | Telepathic Vote Counting | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `aus`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101957` | Tenebrous Form | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `obt`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100097` | The Art of Memory | Action Modifier | 1 | Scaffolded eligibility gating (type: `modifier`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100622` | The Eldest Are Kholo | Action Modifier / Reaction | 2 | Scaffolded eligibility gating (type: `modifier/reaction`, clan: `Ravnos`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100849` | The Grandest Trick | Action Modifier | 1 | Scaffolded eligibility gating (type: `modifier`, clan: `Kiasyd`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100873` | The Guruhi Are the Land | Action Modifier | 1 | Scaffolded eligibility gating (type: `modifier`, clan: `Guruhi`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101062` | The Kiss of Ra | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `for`, bloodCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101226` | The Missing Voice | Action Modifier | 3 | Scaffolded eligibility gating (type: `modifier`, disciplines: `mel cel`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101575` | The Red Question | Action Modifier | 1 | Scaffolded eligibility gating (type: `modifier`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101805` | The Sleeping Mind | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `dom`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101975` | Those Who Endure Judge | Action Modifier | 1 | Scaffolded eligibility gating (type: `modifier`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101998` | Touch of Clarity | Action Modifier / Reaction | 4 | Scaffolded eligibility gating (type: `modifier/reaction`, disciplines: `dem`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102011` | Transfusion | Action Modifier | 3 | Scaffolded eligibility gating (type: `modifier`, disciplines: `thn nec`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102026` | Trochomancy | Action Modifier | 3 | Scaffolded eligibility gating (type: `modifier`, disciplines: `aus nec`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102041` | True Love's Face | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `obf pre`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102044` | Truth of a Thousand Lies | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `ser`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102058` | Uncontrollable Rage | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `pro`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102059` | Uncontrolled Impulse | Action Modifier | 1 | Scaffolded eligibility gating (type: `modifier`, clan: `Ishtarri`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102062` | Under My Skin | Action Modifier | 3 | Scaffolded eligibility gating (type: `modifier`, disciplines: `thn obf`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102064` | Under the Skin | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `aus pre`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102070` | Unexpected Coalition | Action Modifier / Reaction | 2 | Scaffolded eligibility gating (type: `modifier/reaction`, clan: `Brujah antitribu`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102073` | Unholy Radiance | Action Modifier / Reaction | 2 | Scaffolded eligibility gating (type: `modifier/reaction`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102077` | Unleash the Hounds | Action Modifier | 3 | Scaffolded eligibility gating (type: `modifier`, disciplines: `vis dom`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102263` | Unleashing the Bestial Soul | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `dom`, clan: `Salubri`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102346` | Unthinkable Humiliation | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `pot pre`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102097` | Veil the Legions | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `obf`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102100` | Velvet Tongue | Action Modifier / Reaction | 4 | Scaffolded eligibility gating (type: `modifier/reaction`, disciplines: `ser`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102104` | Venenation | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `ser`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102124` | Virtuosa | Action Modifier | 3 | Scaffolded eligibility gating (type: `modifier`, disciplines: `mel pre`, bloodCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102264` | Visions of Gehenna | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `pre`, clan: `Ravnos`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102138` | Walk of Caine | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `san`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102140` | Walk through Arcadia | Action Modifier | 1 | Scaffolded eligibility gating (type: `modifier`, clan: `Malkavian antitribu`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102143` | Wanderer's Counsel | Action Modifier / Reaction | 2 | Scaffolded eligibility gating (type: `modifier/reaction`, clan: `Akunanse`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102168` | Weigh the Heart | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `aus ser`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102285` | Where the Veil Thins | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `obl`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102183` | Will-o'-the-Wisp | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `chi`, bloodCost: `X`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102204` | Zapaderin | Action Modifier | 1 | Scaffolded eligibility gating (type: `modifier`, clan: `Ravnos`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102205` | Zephyr | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `cel`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102370` | Backroom Deal | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102376` | Deadly Secrets | Action Modifier | 2 | Scaffolded eligibility gating (type: `modifier`, disciplines: `obf`, clan: `Nosferatu`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |

</details>


<details>
<summary>Actions — 443 unfinished cards (source: StandardCardsActions.java)</summary>

Source: [StandardCardsActions.java](../vtes-engine/src/main/java/net/vekn/vtes/cards/StandardCardsActions.java)

| ID | Card | Type | Actions | Current Behavior | Status |
|---|---|---|---:|---|---|
| `100002` | 419 Operation | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Osebo`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100004` | Abactor | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100006` | Abbot | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100008` | Ablative Skin | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `for`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100010` | Abomination | Action | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102309` | Abuse of Power | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100028` | Ahrimane Protectorate | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Ahrimane`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100046` | Ambush | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100057` | Anarch Secession | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100068` | Anima Gathering | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `aus`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100072` | Anonymous Freight | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100075` | Antithesis | Action | 1 | Scaffolded eligibility gating (type: `action`, disciplines: `jud`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100079` | Aranthebes, The Immortal | Action | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100088` | Armor of Terra | Action | 3 | Scaffolded eligibility gating (type: `action`, disciplines: `vis tha`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100093` | Army of Rats | Action | 1 | Scaffolded eligibility gating (type: `action`, disciplines: `ani`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100094` | Arson | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100099` | Art Scam | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Toreador antitribu`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100100` | Art's Traumatic Essence | Action | 3 | Scaffolded eligibility gating (type: `action`, disciplines: `mel aus`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100109` | Atonement | Action | 1 | Scaffolded eligibility gating (type: `action`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100110` | Augur | Action | 1 | Scaffolded eligibility gating (type: `action`, disciplines: `viz`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102310` | Augury of Doom | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100128` | Baltimore Purge | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100129` | Bamba | Action | 1 | Scaffolded eligibility gating (type: `action`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100134` | Barrenness | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `mal`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100142` | Bauble | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `vic`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100150` | Belonging Grants Protection | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100155` | Bestow Vigor | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `for`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100159` | Big Game | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100162` | Biothaumaturgic Experiment | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `tha`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100167` | Black Hand Emissary | Action | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100168` | Black Hand Ritual | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100169` | Black Metamorphosis | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `obt`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100173` | Blackmail | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `obf`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100179` | Blessed Audience | Action | 3 | Scaffolded eligibility gating (type: `action`, disciplines: `mel aus`, bloodCost: `X`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100182` | Blessing of Chaos | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `dem`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100185` | Blessing of the Name | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Salubri antitribu`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100191` | Blithe Acceptance | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `obf`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100194` | Blood Bond | Action | 1 | Scaffolded eligibility gating (type: `action`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100197` | Blood Clots | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `qui`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100200` | Blood Feast | Action | 1 | Scaffolded eligibility gating (type: `action`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100202` | Blood Hunt | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100213` | Blood Tempering | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `for qui`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100204` | Blood of Sandman | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `tha`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100206` | Blood of the Sabbat | Action | 1 | Scaffolded eligibility gating (type: `action`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100218` | Bloodbath | Action | 1 | Scaffolded eligibility gating (type: `action`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100220` | Blooding | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100222` | Bloodlust | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `pre`, bloodCost: `X`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100225` | Bloodwork | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100234` | Bond | Action | 1 | Scaffolded eligibility gating (type: `action`, disciplines: `inn`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100240` | Border Skirmish | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102247` | Break the Bonds | Action | 7 | Scaffolded eligibility gating (type: `action`, disciplines: `ani obf pre`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100253` | Brick Laying | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `pot`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100256` | Brother in Arms | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Salubri antitribu`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100263` | Brutal Influence | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `pot`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100265` | Bujo | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Ravnos`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100280` | Call the Great Beast | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Baali`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100300` | Carrion Coffin | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `pro`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100305` | Cat Burglary | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `cel`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100313` | Celestial Harmony | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `aus`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100316` | Chain of Command | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `dom`, bloodCost: `X`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100318` | Chair of Hades | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `nec`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100320` | Chameleon | Action | 1 | Scaffolded eligibility gating (type: `action`, bloodCost: `X`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100330` | Charge of the Buffalo | Action | 3 | Scaffolded eligibility gating (type: `action`, disciplines: `spi for`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100334` | Charming Lobby | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `pre`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100336` | Cheat the Fates | Action | 3 | Scaffolded eligibility gating (type: `action`, disciplines: `tem pre`, bloodCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102246` | Childe of the Revolution | Action | 1 | Scaffolded eligibility gating (type: `action`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100340` | Children of Stone | Action | 3 | Scaffolded eligibility gating (type: `action`, disciplines: `vis tha`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100341` | Chill of Oblivion | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `nec`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100345` | Choir | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `mel`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100346` | Chronicle of the Lost Tribe | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100353` | Clan Impersonation | Action | 1 | Scaffolded eligibility gating (type: `action`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100355` | Clandestine Contract | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Banu Haqim`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100357` | Cleansing Ritual | Action | 3 | Scaffolded eligibility gating (type: `action`, disciplines: `obe dom`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100359` | Clio's Kiss | Action | 3 | Scaffolded eligibility gating (type: `action`, disciplines: `tem dom`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100360` | Cloak of Blood | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100365` | Clotho's Gift | Action | 3 | Scaffolded eligibility gating (type: `action`, disciplines: `tem obf`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100369` | Coagulated Entity | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `san`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100375` | Cold Amber's Hold | Action | 1 | Scaffolded eligibility gating (type: `action`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100384` | Command the Legion | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `dom`, bloodCost: `X`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100387` | Community Justice | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100388` | Compel the Spirit | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `nec`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100391` | Conceal | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `obf`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100393` | Concert Tour | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Daughter of Cacophony`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100395` | Concordance | Action | 3 | Scaffolded eligibility gating (type: `action`, disciplines: `dai ser`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100396` | Condemn the Sins of the Father | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `qui`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100397` | Condemnation: Betrayed | Action | 3 | Scaffolded eligibility gating (type: `action`, disciplines: `dai ser`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100398` | Condemnation: Doomed | Action | 3 | Scaffolded eligibility gating (type: `action`, disciplines: `dai obf`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100399` | Condemnation: Languid | Action | 3 | Scaffolded eligibility gating (type: `action`, disciplines: `dai pre`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100400` | Condemnation: Mute | Action | 3 | Scaffolded eligibility gating (type: `action`, disciplines: `dai chi`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100413` | Consecration Rites | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100415` | Consignment to Duat | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `ser`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100416` | Constant Revolution | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100418` | Contagion | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `dai`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100430` | Corruption | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Ministry`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100436` | Covenant of Blood | Action | 1 | Scaffolded eligibility gating (type: `action`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100440` | Create Gargoyle | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Tremere / Tremere antitribu`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100441` | Creation Rites | Action | 1 | Scaffolded eligibility gating (type: `action`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102213` | Creeping Sabotage | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Nosferatu`, bloodCost: `X`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100477` | Cryptic Mission | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `tha`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100479` | Cull the Herd | Action | 1 | Scaffolded eligibility gating (type: `action`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100486` | Daemonic Possession | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `nec`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102314` | Dance of the Dead | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100494` | Dark Mirror of the Mind | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100509` | Death Pact | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `nec`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100512` | Decompose | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `thn`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100514` | Deep Cover Agent | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100515` | Deep Song | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `ani`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100517` | Defender of the Haven | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Tremere / Tremere antitribu`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100527` | Derange | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Malkavian / Malkavian antitribu`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100528` | Descent into Darkness | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `obt`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100530` | Despiral | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Ishtarri`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100531` | Destructive Secrets | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Nosferatu`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100552` | Disciple of Lazarus | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Harbinger of Skulls`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100556` | Dismemberment of Osiris | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `ser`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100559` | Distant Friend | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `dom pre`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100560` | Distraction | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `cel`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100561` | Dive Bomb | Action | 1 | Scaffolded eligibility gating (type: `action`, disciplines: `fli`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100562` | Dive into Madness | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `dem`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100566` | Divine Sign | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `nec`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100573` | Dominate Kine | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `dom`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100587` | Dream World | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `pre`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100589` | Drink the Blood of Ahriman | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Lasombra`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100592` | Dual Form | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `pro`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100603` | Earth-Feeder | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100611` | Ecstatic Agony | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `aus`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100614` | Edge Vitiation | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `ser`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100615` | Edged Illusion | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `chi`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100635` | Emergency Powers | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100637` | Emergency Rations | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Nagaraja`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100642` | Enforcer | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Osebo`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100643` | Engling Fury | Action | 3 | Scaffolded eligibility gating (type: `action`, disciplines: `spi for`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100647` | Enrage | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `pre`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102320` | Enthrall | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `obf pre`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100650` | Enticement | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `ser`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100652` | Entrancement | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `pre`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100653` | Entrenching | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100655` | Epiphany | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100658` | Erosion | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `qui`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100660` | Esbat | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100663` | Esprit de Corps | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `pot pre`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100666` | Eternal Vigilance | Action | 1 | Scaffolded eligibility gating (type: `action`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100669` | Ex Nihilo | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `nec`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100673` | Exile | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `pre`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100701` | Fantasy World | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `chi`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100703` | Far Mastery | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `dom`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100708` | Fatuus Mastery | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `chi`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102248` | Feast of the Soul's Secrets | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `dom`, clan: `Salubri`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100712` | Fee Stake: Boston | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100713` | Fee Stake: Corte | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100714` | Fee Stake: Los Angeles | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100715` | Fee Stake: New York | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100716` | Fee Stake: Perth | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100717` | Fee Stake: Seattle | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100718` | Feline Saboteur | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `ani obf`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100725` | Field Training | Action | 1 | Scaffolded eligibility gating (type: `action`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100726` | Fiendish Tongue | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100727` | Fifth Tradition: Hospitality | Action | 1 | Scaffolded eligibility gating (type: `action`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100733` | Fire Dance | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100735` | Fire on the Mountain | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100746` | Fleecing the Gaje | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Ravnos`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100747` | Fleetness | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `cel`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100752` | Flurry of Action | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `cel`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100759` | Force of Will | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `for`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100770` | Form of Corruption | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `ser`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100780` | Founders of the Ebony Kingdom | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Guruhi`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100782` | Fourth Tradition: The Accounting | Action | 1 | Scaffolded eligibility gating (type: `action`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100795` | Frozen Object | Action | 3 | Scaffolded eligibility gating (type: `action`, disciplines: `tem ser`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100801` | Games of Instinct | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100812` | Gather | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Gangrel`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100813` | Gear Up | Action | 3 | Scaffolded eligibility gating (type: `action`, disciplines: `nec pre vic`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100816` | Ghost-Eater | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Harbinger of Skulls`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100827` | Gift of Proteus | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Gangrel`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100840` | Go Anarch | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100841` | Goblinism | Action | 3 | Scaffolded eligibility gating (type: `action`, disciplines: `myt pot`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100846` | Gramle | Action | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100851` | Grasp the Ghostly | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `nec`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100852` | Graverobbing | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `dom`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100854` | Greater Curse | Action | 3 | Scaffolded eligibility gating (type: `action`, disciplines: `mal dai`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100856` | Gremlins | Action | 3 | Scaffolded eligibility gating (type: `action`, disciplines: `myt dom`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100864` | Guard Duty | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100885` | Haqim's Law: Leadership | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Banu Haqim`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100886` | Harass | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100888` | Harmony | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Daughter of Cacophony`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100889` | Harvest Rites | Action | 1 | Scaffolded eligibility gating (type: `action`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100892` | Hatchling | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Gargoyle`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100893` | Haunt | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `nec`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100896` | Haven Hunting | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100901` | Healing Touch | Action | 3 | Scaffolded eligibility gating (type: `action`, disciplines: `obe cel`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100902` | Heart of Darkness | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `ser`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100913` | Heroic Might | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `pot`, bloodCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100917` | Hidden Pathways | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `obf`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100931` | Hive Mind | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `san`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100937` | Horseshoes | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `pot`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100941` | Hourglass of the Mind | Action | 3 | Scaffolded eligibility gating (type: `action`, disciplines: `tem pot`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102228` | Hunter's Mark | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `cel tha`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102356` | Hunting the Beast | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `aus`, clan: `Salubri`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100952` | Illegalism | Action | 7 | Scaffolded eligibility gating (type: `action`, disciplines: `cel chi pre`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100955` | Illusory Resources | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `chi`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100961` | Imperial Decree | Action | 1 | Scaffolded eligibility gating (type: `action`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100988` | Inquisition | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100990` | Inside Dirt | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Nosferatu antitribu`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101016` | Jack of Both Sides | Action | 1 | Scaffolded eligibility gating (type: `action`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101021` | Jar the Soul | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `nec`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101028` | Judgment: Camarilla Segregation | Action | 1 | Scaffolded eligibility gating (type: `action`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101029` | Judgment: Death to the Brujah! | Action | 1 | Scaffolded eligibility gating (type: `action`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101034` | Kaymakli Barrier | Action | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101041` | Keystone Kine | Action | 7 | Scaffolded eligibility gating (type: `action`, disciplines: `cel nec obf`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101043` | Khabar: Glory | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Banu Haqim`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101045` | Khabar: Loyalty | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Banu Haqim`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101046` | Khazar's Diary (Endless Night) | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Giovanni`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101050` | Kindred Intelligence | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Nosferatu`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101061` | Kiss of Lachesis | Action | 3 | Scaffolded eligibility gating (type: `action`, disciplines: `tem ser`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101083` | Leech | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101085` | Legacy | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101090` | Legend of the Leopard | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Osebo`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101092` | Legion | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101101` | Liberty Club Intrigue | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101105` | Lifeless Tongues | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `nec`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102229` | Line Brawl | Action | 3 | Scaffolded eligibility gating (type: `action`, disciplines: `cel pot pre`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101113` | Little Mountain Cemetery | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Samedi`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101118` | Lock | Action | 1 | Scaffolded eligibility gating (type: `action`, disciplines: `def`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101119` | Loki's Gift | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `pro`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101123` | Lord of Serenity | Action | 3 | Scaffolded eligibility gating (type: `action`, disciplines: `obe for`, bloodCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101124` | Loss | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `qui`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101132` | Lunatic Eruption | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `dem`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101134` | Lure of the Serpent | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `ser`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101138` | Madman's Quill | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `aus dem`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101143` | Magic of the Smith | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `tha`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101147` | Make the Misere | Action | 7 | Scaffolded eligibility gating (type: `action`, disciplines: `cel obf pot`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101161` | Mantle of the Bestial Majesty | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `pro`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101166` | Mark of Damnation | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `ser`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101170` | Marked Territory | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Gangrel antitribu`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101173` | Martial Ritus | Action | 1 | Scaffolded eligibility gating (type: `action`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101176` | Masai Blood Milk | Action | 1 | Scaffolded eligibility gating (type: `action`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101180` | Masochism | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `for`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101185` | Mass Reality | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `chi`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101200` | Memory's Fading Glimpse | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `obf`, bloodCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101205` | Mesmerize | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `dom`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101206` | Mesu Bedshet | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Ministry`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101211` | Mind Numb | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `pre`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101212` | Mind of a Child | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `dem`, bloodCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101213` | Mind of a Killer | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `dem`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101220` | Minor Curse | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `mal`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101241` | Monomancy | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101247` | Movement of the Slow Body | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `pro`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101248` | Mozambique Allure | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101255` | Muricia's Call | Action | 3 | Scaffolded eligibility gating (type: `action`, disciplines: `ani spi`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101257` | Muse of Flame | Action | 1 | Scaffolded eligibility gating (type: `action`, disciplines: `ven`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101258` | Mustajib | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101280` | New Management | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101281` | New Moon Sigil | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `spi`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101283` | Night Moves | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `obf`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101284` | Nightmare Curse | Action | 3 | Scaffolded eligibility gating (type: `action`, disciplines: `aus chi`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101291` | No Secrets From the Magaji | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101296` | Nose of the Hound | Action | 3 | Scaffolded eligibility gating (type: `action`, disciplines: `spi aus`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101297` | Nosferatu Bestial | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Nosferatu`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101301` | Nosferatu Performance Art | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Nosferatu`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101315` | Of Noble Blood | Action | 1 | Scaffolded eligibility gating (type: `action`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101316` | Off Kilter | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Samedi`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101324` | Open War | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101327` | Oppugnant Night | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Blood Brother`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101348` | Panacea | Action | 3 | Scaffolded eligibility gating (type: `action`, disciplines: `obe aus`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101349` | Pandora's Whisper | Action | 3 | Scaffolded eligibility gating (type: `action`, disciplines: `myt nec`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101356` | Passion | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `dem`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101357` | Patagia: Flaps Allowing Limited Flight | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Nosferatu`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101375` | Patronage | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Toreador antitribu`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101376` | Patshiv | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Ravnos`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101392` | Persistent Echo | Action | 3 | Scaffolded eligibility gating (type: `action`, disciplines: `mel aus`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101396` | Petra Resonance | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Malkavian`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102358` | Phantasmagoria | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `pre`, clan: `Ravnos`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101399` | Phobia | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `ser`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102333` | Pillars Fall | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102291` | Pit of Contemplation | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Hecata`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101407` | Poison the Well of Life | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `qui`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101418` | Political Struggle | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Lasombra`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101423` | Possession | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `nec`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101425` | Potio Martyrium | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Tremere / Tremere antitribu`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101446` | Praetorian Backer | Action | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101474` | Precision | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `cel`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101476` | Precognizant Mobility | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `aus`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101481` | Pressing Flesh | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `thn`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101483` | Preternatural Strength | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `pot`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101486` | Principia Discordia | Action | 3 | Scaffolded eligibility gating (type: `action`, disciplines: `aus qui ser`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101488` | Priority Shift | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101489` | Prison of the Mind | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `dem`, bloodCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101495` | Propaganda | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `pre`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101509` | Psychic Projection | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `aus`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101510` | Psychic Veil | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `obf`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102302` | Psychophagia | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Hecata`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101512` | Public Enemy | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101517` | Pulse of the Canaille | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `aus`, bloodCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101215` | Puppet Master | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `dom`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101522` | Purity of the Beast | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101526` | Putrescent Servitude | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `thn`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102335` | Putrescent Sustenance | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `obl tha`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101539` | Rampage | Action | 1 | Scaffolded eligibility gating (type: `action`, disciplines: `pot`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101543` | Rapid Healing | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `for`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101546` | Rastacourere | Action | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101549` | Rave | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101554` | Raw Recruit | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Gargoyle`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101555` | Rayzeel's Song | Action | 3 | Scaffolded eligibility gating (type: `action`, disciplines: `val ani`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101560` | Reality | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `chi`, bloodCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101568` | Recruiting Party | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Ventrue antitribu`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101570` | Recruitment Exercise | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101571` | Recure of the Homeland | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Tremere antitribu`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101574` | Red List | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101579` | Redistribution | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `san`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101582` | Reformation | Action | 3 | Scaffolded eligibility gating (type: `action`, disciplines: `chi dom ser`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101585` | Regeneration | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `for`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101589` | Reindoctrination | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Tremere / Tremere antitribu`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101593` | Release of the Shackled Soul | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `nec`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101603` | Renewed Vigor | Action | 3 | Scaffolded eligibility gating (type: `action`, disciplines: `obe for`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101604` | Repair the Undead Flesh | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `for`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101609` | Resilient Mind | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `for`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101613` | Restoration | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `for`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101615` | Restructure | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `dem`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101616` | Resume the Coil | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `nec`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101617` | Resurrection | Action | 3 | Scaffolded eligibility gating (type: `action`, disciplines: `obe val`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101618` | Retain the Quick Blood | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `cel qui`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101621` | Reunion Kamut | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101624` | Revelation of Ecstasy | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `ser`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101625` | Revelation of the Sire | Action | 1 | Scaffolded eligibility gating (type: `action`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101627` | Revelations | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `aus`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101632` | Rewilding | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Gangrel`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101634` | Riddle Phantastique | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Kiasyd`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101638` | Rise of the Fallen | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101641` | Ritual Challenge | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Gangrel`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101652` | Root of Vitality | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `vic`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101657` | Rubicon | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101661` | Rumble | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101664` | Rutor's Hand | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `tha`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101672` | Sacrificial Lamb | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `obf`, bloodCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101680` | Sanguine Instruction | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101688` | Scarlet Lore | Action | 3 | Scaffolded eligibility gating (type: `action`, disciplines: `myt nec`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101690` | SchreckNET | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Nosferatu`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101700` | Scrounging | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101713` | Seeds of Corruption | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `tha`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101716` | Sense Death | Action | 3 | Scaffolded eligibility gating (type: `action`, disciplines: `val ani`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101720` | Sense Vitality | Action | 3 | Scaffolded eligibility gating (type: `action`, disciplines: `val for`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101721` | Sensory Deprivation | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `chi`, bloodCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101722` | Sensory Overload | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `chi`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101731` | Set's Curse | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `ser`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101746` | Shadow Twin | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `obt`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101739` | Shadow of Taint | Action | 3 | Scaffolded eligibility gating (type: `action`, disciplines: `val dom`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101740` | Shadow of the Beast | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `pro`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101747` | Shadowed Eyes | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `aus obt`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101755` | Shared Nightmare | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `chi`, bloodCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101757` | Shatter the Gate | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Baali`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101759` | Shattering | Action | 3 | Scaffolded eligibility gating (type: `action`, disciplines: `chi dem pro`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101761` | Shattering Crescendo | Action | 3 | Scaffolded eligibility gating (type: `action`, disciplines: `mel pro`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101762` | Sheepdog | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101763` | Shell Break | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Giovanni`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101765` | Shepherd's Innocence | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `ani`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101772` | Show of Force | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `pot pre`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102295` | Shroud of Decay | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `obl`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101777` | Sibyl's Tongue | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Malkavian antitribu`, bloodCost: `X`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101784` | Siphon | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101787` | Sires Command, Childer Inherit | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101788` | Sixth Tradition: Destruction | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101789` | Skaald | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Gangrel`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101796` | Skullduggery | Action | 3 | Scaffolded eligibility gating (type: `action`, disciplines: `obf pre pro`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101801` | Slaughtering the Herd | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `dom`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101803` | Sleep of Reason | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `dem`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101806` | Sleight of Hand | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `chi`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101809` | Smash and Grab | Action | 3 | Scaffolded eligibility gating (type: `action`, disciplines: `ani dem pot`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101826` | Song of Pan | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Kiasyd`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101828` | Songs of the Distant Vitae | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `qui`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101830` | Soul Decoration | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `obf vic`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101831` | Soul Feasting | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `nec`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101834` | Soul Painting | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `aus pre`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101835` | Soul Scan | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `aus`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101833` | Soul of the Earth | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Tremere / Tremere antitribu`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101838` | Sowing Dissension | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101844` | Speed of Thought | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `cel`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101845` | Spell of Life | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Ministry`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101848` | Spirit Marionette | Action | 3 | Scaffolded eligibility gating (type: `action`, disciplines: `obe dom`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102297` | Split the Veil | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Hecata`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101865` | Steal the Mind | Action | 3 | Scaffolded eligibility gating (type: `action`, disciplines: `myt dom`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101866` | Stealing Years | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101895` | Sudario Refraction | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Giovanni`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101897` | Summon History | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `tem`, bloodCost: `X`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101898` | Summon Soul | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `nec`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101900` | Summon the Abyss | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `obt`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101901` | Summon the Serpent | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Ministry`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101903` | Sunrise Service | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101911` | Suspension of Disbelief | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `chi`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101946` | Tattoo Signal | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101947` | Taunt the Caged Beast | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `ani`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101954` | Temptation | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `ser`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101964` | Thanks for the Donation | Action | 1 | Scaffolded eligibility gating (type: `action`, disciplines: `dom`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100030` | The Ailing Spirit | Action | 3 | Scaffolded eligibility gating (type: `action`, disciplines: `obe dom`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100147` | The Becoming | Action | 1 | Scaffolded eligibility gating (type: `action`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100278` | The Call | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `aus dem`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100633` | The Embrace | Action | 1 | Scaffolded eligibility gating (type: `action`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100665` | The Eternal Mask | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `ser`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100786` | The Framing | Action | 1 | Scaffolded eligibility gating (type: `action`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102290` | The Gate of Acheron | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Hecata`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100894` | The Haunting | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `dem`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101263` | The Name Forgotten | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `tha`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101371` | The Path of the Scorched Heart | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `True Brujah`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102232` | The Platinum Protocol | Action | 7 | Scaffolded eligibility gating (type: `action`, disciplines: `obf pre pro`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101422` | The Portrait | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Toreador`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101620` | The Return to Innocence | Action | 1 | Scaffolded eligibility gating (type: `action`, bloodCost: `4`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101863` | The Status Perfectus | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101902` | The Summoning | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `pre`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102024` | The Trick of the Danya | Action | 1 | Scaffolded eligibility gating (type: `action`, disciplines: `chi`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102181` | The Wildebeest | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Ahrimane`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102193` | The World's a Canvas | Action | 3 | Scaffolded eligibility gating (type: `action`, disciplines: `dom obf vic`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101971` | Thin-Blooded Seer | Action | 1 | Scaffolded eligibility gating (type: `action`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101973` | Third Tradition: Progeny | Action | 1 | Scaffolded eligibility gating (type: `action`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101977` | Threading the Path of Orpheus | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Harbinger of Skulls`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101981` | Thrones Crumble | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `ser`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101984` | Tier of Souls | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `ani`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101997` | Total Insanity | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `dem`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102007` | Trainer | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `ani`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102013` | Travelers Obey the Tenets | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102025` | Triole's Revenge | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Brujah`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102045` | Truth of Blood | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `aus qui`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102046` | Tumnimos | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Ravnos`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102306` | Umbrous Clutch | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `obl`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102056` | Unburdening the Bestial Soul | Action | 3 | Scaffolded eligibility gating (type: `action`, disciplines: `obe ani`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102063` | Under Siege | Action | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102067` | Undue Influence | Action | 3 | Scaffolded eligibility gating (type: `action`, disciplines: `chi pre qui`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102076` | Unleash Hell's Fury | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `dai`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102082` | Unwholesome Bond | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `san`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102093` | Vaticination | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `True Brujah`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102094` | Vaulderie | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102112` | Vermin Channel | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Nosferatu antitribu`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102118` | Victim of Habit | Action | 1 | Scaffolded eligibility gating (type: `action`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102122` | Violation of Trust | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102125` | Visionquest | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Ahrimane`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102135` | Vulture's Buffet | Action | 3 | Scaffolded eligibility gating (type: `action`, disciplines: `spi obf`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102145` | War Party | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102146` | Warding the Beast | Action | 3 | Scaffolded eligibility gating (type: `action`, disciplines: `val pre`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102159` | Waters of Duat | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Ministry`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102160` | Wave of Insanity | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `dem`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102165` | Web of Knives Recruit | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Banu Haqim`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102172` | Well-Marked | Action | 1 | Scaffolded eligibility gating (type: `action`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102175` | Whispers from the Dead | Action | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `nec`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102182` | Will of the Council | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102187` | Wise Spider | Action | 1 | Scaffolded eligibility gating (type: `action`, clan: `Akunanse`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102206` | Zillah's Tears | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102209` | Zip Line | Action | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |

</details>


<details>
<summary>Allies & Retainers — 171 unfinished cards (source: StandardCardsAlliesAndRetainers.java)</summary>

Source: [StandardCardsAlliesAndRetainers.java](../vtes-engine/src/main/java/net/vekn/vtes/cards/StandardCardsAlliesAndRetainers.java)

| ID | Card | Type | Actions | Current Behavior | Status |
|---|---|---|---:|---|---|
| `102217` | 47th Street Royals | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Brujah`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100014` | Abyssal Hunter | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Lasombra`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102286` | Aggressive Corpse | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Hecata`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100033` | Akhenaten, The Sun Pharaoh | Ally | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `4`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100039` | Alia, God's Messenger | Ally | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100042` | Amam the Devourer | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Ministry`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100044` | Ambrosius, The Ferryman | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Giovanni`, poolCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100051` | Ananasi Vampirephile | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Guruhi`, poolCost: `4`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100080` | Arcane Appraiser | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Toreador`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100083` | Arcanum Investigator | Ally | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100090` | Arms Dealer | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Brujah`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100103` | Asanbonsam Ghoul | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Tzimisce`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100160` | Bima | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Ministry`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100170` | Black Spiral Buddy | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Gangrel antitribu`, poolCost: `4`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102293` | Bone Shambler | Ally | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `obl`, clan: `Hecata`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100254` | Brigitte Gebauer | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Giovanni`, poolCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100276` | Caiaphas Smith | Ally | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100286` | Camarilla Vitae Slave | Retainer | 1 | Scaffolded eligibility gating (type: `action`, clan: `Lasombra`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100298` | Carlton Van Wyk | Ally | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100331` | Charigger, The Axe | Retainer | 1 | Scaffolded eligibility gating (type: `action`, clan: `Giovanni`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100335` | Charnas the Imp | Retainer | 1 | Scaffolded eligibility gating (type: `action`, clan: `Tremere`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102234` | City Star Taxi | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Ravnos`, poolCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100427` | Corpse Balloon | Retainer | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `vic`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100428` | Corpse Minion | Retainer | 1 | Scaffolded eligibility gating (type: `action`, clan: `Tremere`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100429` | Corrupt Construction | Ally | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `vic`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100434` | Courier | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Nosferatu antitribu`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100475` | Cry Wolf | Ally | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100476` | Crypt's Sons | Retainer | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102235` | Dark Web Procurer | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Banu Haqim`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100500` | Dauntain Black Magician | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Malkavian antitribu`, poolCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100536` | Deviki Prasanta | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Banu Haqim`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100568` | Dog Pack | Retainer | 1 | Scaffolded eligibility gating (type: `action`, clan: `Gangrel`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102220` | Double Deuce | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Gangrel`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100579` | Draeven Softfoot | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Kiasyd`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102317` | Dread Mastiff | Retainer | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `ani`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100593` | Duma Rafiki | Retainer | 1 | Scaffolded eligibility gating (type: `action`, clan: `Akunanse`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102237` | ECTU Operative | Ally | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100607` | Eccentric Billionaire | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Toreador antitribu`, poolCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100626` | Elephant Guardian | Retainer | 1 | Scaffolded eligibility gating (type: `action`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100634` | Emerald Legionnaire | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Harbinger of Skulls`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100661` | Escaped Mental Patient | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Malkavian antitribu`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100692` | Faithful Servant | Retainer | 1 | Scaffolded eligibility gating (type: `action`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100719` | Felix "Fix" Hessian | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Giovanni`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102249` | Feral Hound | Retainer | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `ani`, clan: `Ravnos`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102322` | Fiorella, Empty One | Ally | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100776` | Fortune Teller | Retainer | 1 | Scaffolded eligibility gating (type: `action`, clan: `Ravnos`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102324` | Freakish Conglomeration | Ally | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `obl tha`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100808` | Gargoyle Slave | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Tremere antitribu`, poolCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100817` | Ghoul Escort | Retainer | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100818` | Ghoul Messenger | Retainer | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100819` | Ghoul Retainer | Retainer | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100821` | Ghouled Street Thug | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Pander`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100823` | Gianna di Canneto | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Giovanni`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100832` | Giulia Giovanni Abruzzina | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Giovanni`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100833` | Giuseppe, Gravedigger | Retainer | 1 | Scaffolded eligibility gating (type: `action`, clan: `Giovanni`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100844` | Goth Band | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Toreador antitribu`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102326` | Gravebound Drone | Ally | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `obl`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100855` | Gregory Winter | Ally | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100858` | Grey Thorne | Ally | 1 | Scaffolded eligibility gating (type: `action`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100867` | Guardian Ghoul | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Tzimisce`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100875` | Gypsies | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Gangrel`, poolCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100890` | Harzomatuili | Ally | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `5`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100891` | Hatch the Viper | Retainer | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `pro ser`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102327` | Heartrender | Ally | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100911` | Hellhound | Ally | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100912` | Herald of Topheth | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Baali`, poolCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100914` | Hexaped | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Tremere antitribu`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100929` | High Top | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Ahrimane`, poolCost: `4`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100932` | Homunculus | Retainer | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `pro`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100956` | Ilomba | Retainer | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100966` | Impundulu | Ally | 1 | Scaffolded eligibility gating (type: `action`, bloodCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100978` | Infernal Familiar | Retainer | 1 | Scaffolded eligibility gating (type: `action`, disciplines: `tha`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100981` | Infernal Servitor | Ally | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `dai`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100983` | Informant | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Ishtarri`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101017` | Jackal | Retainer | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `ani`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101018` | Jackie Therman | Retainer | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101047` | Kherebutu | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Ministry`, poolCost: `5`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101094` | Leonardo, Mortician | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Giovanni`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101129` | Loyal Street Gang | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Brujah`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101148` | Malajit Chandramouli | Retainer | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101164` | Marijava Ghoul | Retainer | 1 | Scaffolded eligibility gating (type: `action`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101165` | Marijava Thuggee | Ally | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101182` | Masquer | Retainer | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `nec`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101194` | Mehemet of the Ahl-i-Batin | Ally | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101197` | Member of the Entourage | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Daughter of Cacophony`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102239` | Michael Harris, the Incinerator | Ally | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101231` | Moise Kasavubu | Ally | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101250` | Muddled Vampire Hunter | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Malkavian`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101261` | Mylan Horseed | Ally | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101264` | Nar-Sheptha | Retainer | 1 | Scaffolded eligibility gating (type: `action`, clan: `Banu Haqim`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101270` | Neighborhood Watch Commander | Ally | 1 | Scaffolded eligibility gating (type: `action`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101272` | Nephandus | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Tremere antitribu`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101273` | Nephren-Ka | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Ministry`, poolCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101293` | Nocturn | Ally | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `obt`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101317` | Ohoyo Hopoksia (Bastet) | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Ahrimane`, poolCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101320` | Omael Kuman | Retainer | 1 | Scaffolded eligibility gating (type: `action`, clan: `Banu Haqim`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101329` | Order of Hermes Cabal | Ally | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `4`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101333` | Ossian | Ally | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101337` | Outcast Mage | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Tremere`, poolCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101340` | Owl Companion | Retainer | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `ani`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101411` | Political Ally | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Ventrue`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101412` | Political Antagonist | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Ventrue antitribu`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101419` | Ponticulus | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Tremere`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101484` | Priestess of Sekhmet | Retainer | 1 | Scaffolded eligibility gating (type: `action`, clan: `Ministry`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101491` | Procurer | Ally | 1 | Scaffolded eligibility gating (type: `action`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101519` | Puppeteer | Ally | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `nec`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101527` | Qetu the Evil Doer | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Ministry`, poolCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101537` | Rafastio Ghoul | Ally | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101545` | Raptor | Retainer | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `ani`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101556` | Razor Bat | Retainer | 1 | Scaffolded eligibility gating (type: `action`, clan: `Gargoyle`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101563` | Reanimated Corpse | Ally | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `thn`, bloodCost: `X`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101576` | Redcap Wilder | Retainer | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `myt`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101600` | Remnant of the Endless Storm | Ally | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `6`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101602` | Renegade Garou | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Gangrel`, poolCost: `5`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101605` | Repo Man | Ally | 1 | Scaffolded eligibility gating (type: `action`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101612` | Resplendent Protector | Retainer | 1 | Scaffolded eligibility gating (type: `action`, clan: `Toreador`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101644` | Robert Carter | Retainer | 1 | Scaffolded eligibility gating (type: `action`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101645` | Rock Cat | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Gargoyle`, poolCost: `4`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101650` | Rom Gypsy | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Ravnos`, poolCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102304` | Rotting Behemoth | Ally | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `obl`, clan: `Hecata`, bloodCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101665` | Saatet-ta | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Ministry`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101675` | Samuel Haight | Ally | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `5`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101687` | Scapelli, The Family "Mechanic" | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Giovanni`, poolCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102292` | Screamer | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Hecata`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101734` | Shade | Retainer | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `obt`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101737` | Shadow Court Satyr | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Gangrel antitribu`, poolCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101750` | Shaman | Retainer | 1 | Scaffolded eligibility gating (type: `action`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101751` | Shambling Hordes | Ally | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `nec`, bloodCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102296` | Spectral Servitor | Ally | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `obl`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101853` | Spiritual Protector | Retainer | 1 | Scaffolded eligibility gating (type: `action`, clan: `Giovanni`, bloodCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101873` | Stone Dog | Retainer | 1 | Scaffolded eligibility gating (type: `action`, clan: `Gargoyle`, poolCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101892` | Succubus | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Tremere antitribu`, poolCost: `4`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101910` | Survivalist | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Brujah antitribu`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101914` | Swarm | Retainer | 1 | Scaffolded eligibility gating (type: `action`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102360` | Szlachta Assistant | Retainer | 1 | Scaffolded eligibility gating (type: `action`, clan: `Tzimisce`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102361` | Szlachta Bodyguard | Retainer | 1 | Scaffolded eligibility gating (type: `action`, clan: `Tzimisce`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101930` | Talaq, The Immortal | Ally | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101937` | Tara, The Hollow One | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Ravnos`, poolCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101961` | Terrorists | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Banu Haqim`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101963` | Thadius Zho | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Tremere`, poolCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100259` | The Bruisers | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Brujah antitribu`, poolCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100822` | The Ghouls of Plaza Morer\u00eda | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Banu Haqim`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101063` | The Knights | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Brujah`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101799` | The Slashers | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Brujah`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102363` | The Vozhd of Gravesend | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Tzimisce`, poolCost: `4`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102364` | The Vozhd of Juiz de Fora | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Tzimisce`, poolCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102267` | The Vozhd of Sofia | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Tzimisce`, poolCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102365` | The Vozhd of Szczecin | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Tzimisce`, poolCost: `4`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102047` | Tunnel Runner | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Akunanse`, poolCost: `4`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102048` | Tutu the Doubly Evil One | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Ministry`, poolCost: `4`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102344` | Twisted Bloodhound | Retainer | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102053` | Tye Cooper | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Giovanni`, poolCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102065` | Underbridge Stray | Ally | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `ani`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102087` | Vagabond Mystic | Ally | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102245` | Valerie Diaz, Antigen Commander | Ally | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102103` | Veneficti | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Baali`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102107` | Vengeful Spirit | Retainer | 1 | Scaffolded eligibility gating (type: `action`, clan: `Harbinger of Skulls`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102128` | Vivienne G\u00e9roux | Ally | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102141` | Walks-With-Might | Ally | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102144` | War Ghoul | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Tzimisce`, poolCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102173` | Wendell Delburton | Ally | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102174` | Werewolf Pack | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Gangrel`, poolCost: `4`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102191` | Wolf Companion | Retainer | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `ani`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102202` | Young Bloods | Ally | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102210` | Zombie | Retainer | 1 | Scaffolded eligibility gating (type: `action`, clan: `Giovanni`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102367` | Aaron Fletcher, Silent Investor | Ally | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102372` | C\u00e3oera | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Nosferatu`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102380` | Father Anthony | Ally | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102382` | Iara | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Malkavian`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102386` | Mulher de Branco | Ally | 1 | Scaffolded eligibility gating (type: `action`, clan: `Hecata`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102389` | Ron Zertnert, S.A.D. Agent | Ally | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |

</details>


<details>
<summary>Combat — 367 unfinished cards (source: StandardCardsCombat.java)</summary>

Source: [StandardCardsCombat.java](../vtes-engine/src/main/java/net/vekn/vtes/cards/StandardCardsCombat.java)

| ID | Card | Type | Actions | Current Behavior | Status |
|---|---|---|---:|---|---|
| `100013` | Absorb the Mind | Combat | 3 | Scaffolded eligibility gating (disciplines: `myt dom`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100020` | Acrobatics | Combat | 2 | Scaffolded eligibility gating (disciplines: `cel`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100021` | Adaptability | Combat | 2 | Scaffolded eligibility gating (disciplines: `pro`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100027` | Ahriman's Demesne | Combat | 2 | Scaffolded eligibility gating (disciplines: `obt`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100029` | Aid from Bats | Combat | 2 | Scaffolded eligibility gating (disciplines: `ani`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100040` | Alpha Glint | Combat | 2 | Scaffolded eligibility gating (disciplines: `ani for`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100043` | Amaranth | Combat | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100047` | Amria | Combat | 2 | Scaffolded eligibility gating (disciplines: `chi`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100066` | Anesthetic Touch | Combat | 3 | Scaffolded eligibility gating (disciplines: `obe aus`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102349` | Angel's Gift | Combat | 1 | Scaffolded eligibility gating (clan: `Salubri`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102350` | Anticipation | Combat | 2 | Scaffolded eligibility gating (disciplines: `aus`, clan: `Salubri`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100076` | Apparition | Combat | 2 | Scaffolded eligibility gating (disciplines: `chi`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100077` | Apportation | Combat | 2 | Scaffolded eligibility gating (disciplines: `tha`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100087` | Armor of Caine's Fury | Combat | 3 | Scaffolded eligibility gating (disciplines: `val pre`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100089` | Armor of Vitality | Combat | 2 | Scaffolded eligibility gating (disciplines: `for`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102275` | Arms of Ahriman | Combat | 2 | Scaffolded eligibility gating (disciplines: `obl`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100091` | Arms of the Abyss | Combat | 2 | Scaffolded eligibility gating (disciplines: `obt`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100105` | Ashes to Ashes | Combat | 3 | Scaffolded eligibility gating (disciplines: `thn for`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100113` | Aura Reading | Combat | 2 | Scaffolded eligibility gating (disciplines: `aus`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100117` | Autonomic Mastery | Combat | 2 | Scaffolded eligibility gating (disciplines: `dom`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100121` | Baal's Bloody Talons | Combat | 2 | Scaffolded eligibility gating (disciplines: `qui`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100123` | Backflip | Combat | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100124` | Backstab | Combat | 2 | Scaffolded eligibility gating (disciplines: `cel`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100125` | Backstep | Combat | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100138` | Basilisk's Touch | Combat | 3 | Scaffolded eligibility gating (disciplines: `myt pot`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100145` | Bear's Skin | Combat | 2 | Scaffolded eligibility gating (disciplines: `ani pro`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100149` | Behind You! | Combat | 2 | Scaffolded eligibility gating (disciplines: `obf`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100153` | Bestial Vengeance | Combat | 2 | Scaffolded eligibility gating (disciplines: `ani`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100180` | Blessed Blade | Combat | 3 | Scaffolded eligibility gating (type: `reaction`, disciplines: `val`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100183` | Blessing of Durga Syn | Combat | 2 | Scaffolded eligibility gating (disciplines: `chi`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100187` | Blight | Combat | 2 | Scaffolded eligibility gating (disciplines: `nec`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100190` | Blissful Agony | Combat | 3 | Scaffolded eligibility gating (disciplines: `val ani`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100192` | Blood Agony | Combat | 2 | Scaffolded eligibility gating (disciplines: `qui`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100201` | Blood Fury | Combat | 2 | Scaffolded eligibility gating (disciplines: `tha`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100208` | Blood Rage | Combat | 2 | Scaffolded eligibility gating (disciplines: `tha`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100211` | Blood Sweat | Combat | 2 | Scaffolded eligibility gating (disciplines: `qui`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100203` | Blood of Acid | Combat | 2 | Scaffolded eligibility gating (disciplines: `vic`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100205` | Blood of the Cobra | Combat | 2 | Scaffolded eligibility gating (disciplines: `qui`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100214` | Blood to Water | Combat | 2 | Scaffolded eligibility gating (disciplines: `tha`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100219` | Bloodform | Combat | 2 | Scaffolded eligibility gating (disciplines: `vic`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100228` | Body Arsenal | Combat | 2 | Scaffolded eligibility gating (disciplines: `vic`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100230` | Body Flare | Combat | 2 | Scaffolded eligibility gating (disciplines: `pro`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100231` | Body of Sun | Combat | 2 | Scaffolded eligibility gating (disciplines: `pro`, bloodCost: `4`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100232` | Bollix | Combat | 3 | Scaffolded eligibility gating (disciplines: `cel pre tha`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100235` | Bond with the Mountain | Combat | 3 | Scaffolded eligibility gating (disciplines: `vis tha`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100237` | Bone Spur | Combat | 2 | Scaffolded eligibility gating (disciplines: `pro`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100238` | Bonecraft | Combat | 2 | Scaffolded eligibility gating (disciplines: `vic`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100241` | Botched Move | Combat | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100244` | Boxed In | Combat | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100250` | Breath of the Dragon | Combat | 2 | Scaffolded eligibility gating (disciplines: `vic`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100252` | Brick by Brick | Combat | 3 | Scaffolded eligibility gating (disciplines: `vis tha`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100257` | Brother's Blood | Combat | 2 | Scaffolded eligibility gating (disciplines: `san`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100264` | Brute Force | Combat | 2 | Scaffolded eligibility gating (disciplines: `pot`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100271` | Burning Wrath | Combat | 2 | Scaffolded eligibility gating (disciplines: `pot`, bloodCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100273` | Burst of Sunlight | Combat | 2 | Scaffolded eligibility gating (disciplines: `tha`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100281` | Call the Lamprey | Combat | 2 | Scaffolded eligibility gating (disciplines: `obt`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100282` | Call the Wild Hunt | Combat | 2 | Scaffolded eligibility gating (disciplines: `ani pro`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100290` | Canine Horde | Combat | 2 | Scaffolded eligibility gating (disciplines: `ani`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100301` | Carrion Crows | Combat | 2 | Scaffolded eligibility gating (disciplines: `ani`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100304` | Caseless Rounds | Combat | 1 | Scaffolded eligibility gating (poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100307` | Catatonic Fear | Combat | 2 | Scaffolded eligibility gating (disciplines: `pre`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100309` | Cauldron of Blood | Combat | 2 | Scaffolded eligibility gating (disciplines: `tha`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100321` | Chameleon's Colors | Combat | 3 | Scaffolded eligibility gating (disciplines: `spi ani`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100328` | Channeling the Beast | Combat | 1 | Scaffolded eligibility gating (bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100333` | Charismatic Aura | Combat | 2 | Scaffolded eligibility gating (disciplines: `aus pre`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100343` | Chiram's Hold | Combat | 1 | Scaffolded eligibility gating (bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100344` | Chiropteran Marauder | Combat | 2 | Scaffolded eligibility gating (disciplines: `vic`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100349` | Circle | Combat | 1 | Scaffolded eligibility gating (disciplines: `fli`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100356` | Claws of the Dead | Combat | 2 | Scaffolded eligibility gating (disciplines: `pro`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100358` | Cleave | Combat | 1 | Scaffolded eligibility gating (disciplines: `ven`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100363` | Clockwerx | Combat | 2 | Scaffolded eligibility gating (disciplines: `san`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100368` | Coagulate Blood | Combat | 2 | Scaffolded eligibility gating (disciplines: `qui`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100370` | Cobra Fangs | Combat | 2 | Scaffolded eligibility gating (disciplines: `ser`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100376` | Cold Aura | Combat | 2 | Scaffolded eligibility gating (disciplines: `nec`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100377` | Collapse the Arches | Combat | 3 | Scaffolded eligibility gating (disciplines: `vis tha`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100378` | Coma | Combat | 2 | Scaffolded eligibility gating (disciplines: `dem`, bloodCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100389` | Compress | Combat | 3 | Scaffolded eligibility gating (disciplines: `thn pot`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100392` | Concealed Weapon | Combat | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100403` | Conflagration | Combat | 3 | Scaffolded eligibility gating (disciplines: `dai pot`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100408` | Conquer the Beast | Combat | 2 | Scaffolded eligibility gating (disciplines: `ani`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102352` | Contraband | Combat | 2 | Scaffolded eligibility gating (disciplines: `obf`, clan: `Ravnos`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100423` | Coordinate Attacks | Combat | 2 | Scaffolded eligibility gating (disciplines: `san`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100439` | Crawling Chamber | Combat | 3 | Scaffolded eligibility gating (disciplines: `vis tha`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100443` | Creeping Infection | Combat | 2 | Scaffolded eligibility gating (disciplines: `thn`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100488` | Dagon's Call | Combat | 2 | Scaffolded eligibility gating (disciplines: `qui`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100489` | Dam the Heart's River | Combat | 2 | Scaffolded eligibility gating (disciplines: `qui`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102315` | Dance with the Devil | Combat | 2 | Scaffolded eligibility gating (disciplines: `obf tha`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100495` | Dark Steel | Combat | 2 | Scaffolded eligibility gating (disciplines: `obt pot`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100496` | Darkling Trickery | Combat | 3 | Scaffolded eligibility gating (disciplines: `myt obt`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100497` | Darkness Within | Combat | 2 | Scaffolded eligibility gating (disciplines: `obt`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100503` | Dead Hand | Combat | 2 | Scaffolded eligibility gating (disciplines: `nec`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100504` | Dead-End Alley | Combat | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100510` | Death Seeker | Combat | 1 | Scaffolded eligibility gating (clan: `Salubri antitribu`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100508` | Death of the Drum | Combat | 3 | Scaffolded eligibility gating (disciplines: `mel cel`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100511` | Decapitate | Combat | 2 | Scaffolded eligibility gating (disciplines: `pot`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100537` | Devil-Channel: Back | Combat | 3 | Scaffolded eligibility gating (type: `reaction`, disciplines: `abo`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100538` | Devil-Channel: Feet | Combat | 3 | Scaffolded eligibility gating (type: `reaction`, disciplines: `abo`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100539` | Devil-Channel: Hands | Combat | 3 | Scaffolded eligibility gating (type: `reaction`, disciplines: `abo`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100549` | Disarm | Combat | 2 | Scaffolded eligibility gating (disciplines: `pot`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100553` | Disease | Combat | 2 | Scaffolded eligibility gating (disciplines: `qui`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100554` | Disengage | Combat | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100555` | Disguised Weapon | Combat | 2 | Scaffolded eligibility gating (disciplines: `obf`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100558` | Dissolution | Combat | 2 | Scaffolded eligibility gating (disciplines: `pro`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100563` | Diversion | Combat | 3 | Scaffolded eligibility gating (disciplines: `cel for tha`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100576` | Donnybrook | Combat | 3 | Scaffolded eligibility gating (disciplines: `obf pro ser`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100580` | Dragon's Breath Rounds | Combat | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100582` | Drain Essence | Combat | 2 | Scaffolded eligibility gating (disciplines: `tha`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100585` | Drawing Out the Beast | Combat | 2 | Scaffolded eligibility gating (disciplines: `ani`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100597` | Dust Up | Combat | 3 | Scaffolded eligibility gating (disciplines: `ani cel pot`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100596` | Dust to Dust | Combat | 3 | Scaffolded eligibility gating (disciplines: `thn obf`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100601` | Earth Meld | Combat | 2 | Scaffolded eligibility gating (disciplines: `pro`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100602` | Earth Swords | Combat | 3 | Scaffolded eligibility gating (disciplines: `myt pot`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100604` | Earthshock | Combat | 2 | Scaffolded eligibility gating (disciplines: `pot`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100624` | Eldritch Glimmer | Combat | 2 | Scaffolded eligibility gating (disciplines: `tha`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100625` | Elemental Stoicism | Action / Combat | 6 | Scaffolded eligibility gating (type: `action`, disciplines: `for obf`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100651` | Entombment | Combat | 2 | Scaffolded eligibility gating (disciplines: `obt`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100659` | Eruption of Vitae | Combat | 2 | Scaffolded eligibility gating (disciplines: `qui`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100674` | Expiate | Combat | 1 | Scaffolded eligibility gating (disciplines: `mar`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100677` | Exuding Blood | Combat | 2 | Scaffolded eligibility gating (disciplines: `qui`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100679` | Eye of Unforgiving Heaven | Combat | 2 | Scaffolded eligibility gating (disciplines: `aus val`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100681` | Eyes of Blades | Combat | 2 | Scaffolded eligibility gating (disciplines: `aus cel`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100688` | Fade from View | Combat | 2 | Scaffolded eligibility gating (disciplines: `obf`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100693` | Fake Out | Combat | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100702` | Far Fatuus | Combat | 2 | Scaffolded eligibility gating (disciplines: `chi`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100704` | Fast Hands | Combat | 2 | Scaffolded eligibility gating (disciplines: `cel`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100711` | Fear of the Void Below | Combat | 3 | Scaffolded eligibility gating (disciplines: `dai obf`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100734` | Fire in the Blood | Combat | 2 | Scaffolded eligibility gating (disciplines: `pot`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100738` | Fists of Death | Combat | 2 | Scaffolded eligibility gating (disciplines: `pot`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100741` | Flames of the Netherworld | Combat | 3 | Scaffolded eligibility gating (disciplines: `dai tha`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100744` | Flash | Combat | 2 | Scaffolded eligibility gating (disciplines: `cel`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100748` | Flesh Bond | Combat | 2 | Scaffolded eligibility gating (disciplines: `ani`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100749` | Flesh of Marble | Combat | 2 | Scaffolded eligibility gating (disciplines: `pro`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100750` | Fleshcraft | Combat | 2 | Scaffolded eligibility gating (disciplines: `vic`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100751` | Flow Within the Mountain | Combat | 3 | Scaffolded eligibility gating (disciplines: `vis tha`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100753` | Focus the Blood | Combat | 1 | Scaffolded eligibility gating (clan: `Banu Haqim`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100763` | Forearm Block | Combat | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100771` | Form of Mist | Combat | 2 | Scaffolded eligibility gating (disciplines: `pro`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100772` | Form of the Ghost | Combat | 2 | Scaffolded eligibility gating (disciplines: `pro`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102225` | Form of the Wolf | Combat | 2 | Scaffolded eligibility gating (disciplines: `pro`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100783` | Fractura | Combat | 3 | Scaffolded eligibility gating (disciplines: `str cel`, bloodCost: `X`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100784` | Fractured Armament | Combat | 2 | Scaffolded eligibility gating (disciplines: `pot`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100789` | Free Fight | Combat | 2 | Scaffolded eligibility gating (disciplines: `san`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100814` | Gemini's Mirror | Combat | 2 | Scaffolded eligibility gating (disciplines: `obf`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100834` | Glancing Blow | Combat | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100836` | Glaser Rounds | Combat | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100838` | Gleam of Red Eyes | Combat | 2 | Scaffolded eligibility gating (disciplines: `pro`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100850` | Grasp of the Python | Combat | 2 | Scaffolded eligibility gating (disciplines: `ser`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100859` | Groaning Corpse | Combat | 2 | Scaffolded eligibility gating (disciplines: `thn`, bloodCost: `X`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100861` | Groundfighting | Combat | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100862` | Growing Fury | Combat | 2 | Scaffolded eligibility gating (disciplines: `pot`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100879` | Hall of Mirrors | Combat | 2 | Scaffolded eligibility gating (disciplines: `chi`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100900` | Haymaker | Combat | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100907` | Heaven's Gate | Combat | 3 | Scaffolded eligibility gating (disciplines: `obe nec`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100910` | Hell-for-Leather | Combat | 3 | Scaffolded eligibility gating (disciplines: `ani cel obt`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100915` | Hexe | Combat | 3 | Scaffolded eligibility gating (disciplines: `str dai`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100918` | Hidden Strength | Combat | 2 | Scaffolded eligibility gating (disciplines: `for`, bloodCost: `X`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100925` | High Ground | Combat | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100934` | Horrid Form | Combat | 2 | Scaffolded eligibility gating (disciplines: `vic`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100935` | Horrid Reality | Combat | 2 | Scaffolded eligibility gating (disciplines: `chi`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102227` | Hunger of Marduk | Combat | 2 | Scaffolded eligibility gating (disciplines: `tha`, clan: `Banu Haqim`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102329` | Hunting the Quarry | Combat | 2 | Scaffolded eligibility gating (disciplines: `cel tha`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100949` | Ignore the Searing Flames | Combat | 3 | Scaffolded eligibility gating (disciplines: `dai ser`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100954` | Illusions of the Kindred | Combat | 2 | Scaffolded eligibility gating (disciplines: `chi`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100958` | Immense Size | Combat | 2 | Scaffolded eligibility gating (disciplines: `vic`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100962` | Imposing Phantasm | Combat | 2 | Scaffolded eligibility gating (disciplines: `chi`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100963` | Imprison | Combat | 1 | Scaffolded eligibility gating (disciplines: `jud`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100965` | Improvised Tactics | Combat | 3 | Scaffolded eligibility gating (disciplines: `aus pot pro`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100971` | Increased Strength | Combat | 2 | Scaffolded eligibility gating (disciplines: `pot`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100973` | Indomitability | Combat | 2 | Scaffolded eligibility gating (disciplines: `for`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100977` | Infection | Combat | 3 | Scaffolded eligibility gating (disciplines: `thn for`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100980` | Infernal Pursuit | Combat | 2 | Scaffolded eligibility gating (disciplines: `cel`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100982` | Inflict | Combat | 1 | Scaffolded eligibility gating (disciplines: `mar`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100986` | Inner Essence | Combat | 2 | Scaffolded eligibility gating (disciplines: `vic`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101005` | Invoke Poison Glands | Combat | 3 | Scaffolded eligibility gating (type: `reaction`, disciplines: `abo`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101006` | Invoking the Beast | Combat | 3 | Scaffolded eligibility gating (type: `reaction`, disciplines: `abo`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101027` | Jua Vema | Combat | 2 | Scaffolded eligibility gating (disciplines: `for`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101057` | King of the Mountain | Combat | 2 | Scaffolded eligibility gating (disciplines: `for`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102330` | Kiss of Cathari | Combat | 2 | Scaffolded eligibility gating (disciplines: `obf pre`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101066` | Kraken's Kiss | Combat | 2 | Scaffolded eligibility gating (disciplines: `vic`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101071` | Lam Into | Combat | 3 | Scaffolded eligibility gating (disciplines: `for pot vic`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101072` | Lapse | Combat | 3 | Scaffolded eligibility gating (disciplines: `tem pot`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101077` | Lead Fist | Combat | 3 | Scaffolded eligibility gating (disciplines: `vis tha`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101079` | Leapfrog | Combat | 3 | Scaffolded eligibility gating (disciplines: `spi obf`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101082` | Leathery Hide | Combat | 1 | Scaffolded eligibility gating (clan: `Gangrel antitribu`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101096` | Lessons in the Steel | Combat | 2 | Scaffolded eligibility gating (disciplines: `aus for`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101107` | Lightning Reflexes | Combat | 2 | Scaffolded eligibility gating (disciplines: `cel`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101111` | Liquefy the Mortal Coil | Combat | 2 | Scaffolded eligibility gating (disciplines: `vic`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101128` | Loving Agony | Combat | 3 | Scaffolded eligibility gating (disciplines: `val ani`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101131` | Lucky Blow | Combat | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101137` | Machine Blitz | Combat | 2 | Scaffolded eligibility gating (disciplines: `tha`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101142` | Magazine | Combat | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101160` | Manstopper Rounds | Combat | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101175` | Martyr's Resilience | Combat | 2 | Scaffolded eligibility gating (disciplines: `aus for`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101178` | Mask Empathy | Combat | 2 | Scaffolded eligibility gating (disciplines: `pre`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101181` | Masque of Judas | Combat | 2 | Scaffolded eligibility gating (disciplines: `aus obf`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101188` | Mayaparisatya | Combat | 2 | Scaffolded eligibility gating (disciplines: `chi`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101196` | Meld with the Land | Combat | 2 | Scaffolded eligibility gating (disciplines: `vic`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101202` | Mercury's Arrow | Combat | 2 | Scaffolded eligibility gating (disciplines: `cel`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101203` | Mercy for Seth | Combat | 2 | Scaffolded eligibility gating (disciplines: `nec`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101204` | Mercy for the Weak | Combat | 1 | Scaffolded eligibility gating (bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101209` | Mighty Grapple | Combat | 2 | Scaffolded eligibility gating (disciplines: `pot`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101235` | Molotov Cocktail | Combat | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102253` | Monstrous Form | Action / Combat | 4 | Scaffolded eligibility gating (type: `action`, disciplines: `dom pro`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102332` | Morbidity | Combat | 2 | Scaffolded eligibility gating (disciplines: `obl tha`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101244` | Morphean Blow | Combat | 3 | Scaffolded eligibility gating (disciplines: `val cel`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101246` | Movement of the Mind | Combat | 2 | Scaffolded eligibility gating (disciplines: `tha`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101251` | Mummify | Combat | 2 | Scaffolded eligibility gating (disciplines: `ser`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101262` | Mythic Form | Combat | 2 | Scaffolded eligibility gating (disciplines: `pro`, bloodCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101268` | Necrosis | Combat | 3 | Scaffolded eligibility gating (disciplines: `thn pot`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101269` | Neebi | Combat | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101288` | Nimble Feet | Combat | 2 | Scaffolded eligibility gating (disciplines: `cel`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101292` | No Trace | Combat | 2 | Scaffolded eligibility gating (disciplines: `obf`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101302` | Nosferatu Putrescence | Combat | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101314` | Octopod | Combat | 2 | Scaffolded eligibility gating (disciplines: `san`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101319` | Olid Loa | Combat | 1 | Scaffolded eligibility gating (clan: `Samedi`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101323` | Open Grate | Combat | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101330` | Orgy of Blood | Combat | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101334` | Oubliette | Combat | 2 | Scaffolded eligibility gating (disciplines: `obt`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101338` | Outside the Hourglass | Combat | 3 | Scaffolded eligibility gating (disciplines: `tem obf`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101342` | Pack Alpha | Combat | 2 | Scaffolded eligibility gating (disciplines: `ani`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102279` | Pass Through Shadow | Combat | 2 | Scaffolded eligibility gating (disciplines: `obl`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101395` | Personal Scourge | Combat | 2 | Scaffolded eligibility gating (disciplines: `dem`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101426` | Pounce | Combat | 1 | Scaffolded eligibility gating (disciplines: `fli`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101482` | Preternatural Evasion | Combat | 2 | Scaffolded eligibility gating (disciplines: `cel`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101485` | Primal Instincts | Combat | 2 | Scaffolded eligibility gating (disciplines: `aus`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101493` | Projectile | Combat | 2 | Scaffolded eligibility gating (disciplines: `cel`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101507` | Psyche! | Combat | 2 | Scaffolded eligibility gating (disciplines: `cel`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101508` | Psychic Assault | Combat | 2 | Scaffolded eligibility gating (disciplines: `aus`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101515` | Pulled Fangs | Combat | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101518` | Punish | Action / Combat | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `red`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101523` | Pursuit | Combat | 2 | Scaffolded eligibility gating (disciplines: `cel`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101524` | Pushing the Limit | Combat | 2 | Scaffolded eligibility gating (disciplines: `pot`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101525` | Putrefaction | Combat | 3 | Scaffolded eligibility gating (disciplines: `thn pre`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101528` | Quick Exit | Combat | 2 | Scaffolded eligibility gating (disciplines: `obf`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101529` | Quick Jab | Combat | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101530` | Quick Meld | Combat | 2 | Scaffolded eligibility gating (disciplines: `pro`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101532` | Quickness | Combat | 2 | Scaffolded eligibility gating (disciplines: `cel`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102336` | Rage of Apedemak | Combat | 2 | Scaffolded eligibility gating (disciplines: `ani pot`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101538` | Raking Talons | Combat | 1 | Scaffolded eligibility gating (clan: `Gargoyle`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101544` | Rapid Thought | Combat | 2 | Scaffolded eligibility gating (disciplines: `cel`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101558` | Read Intentions | Combat | 2 | Scaffolded eligibility gating (disciplines: `aus`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101561` | Reality Mirror | Combat | 1 | Scaffolded eligibility gating (clan: `Malkavian antitribu`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101588` | Rego Motum | Combat | 2 | Scaffolded eligibility gating (disciplines: `tha`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101594` | Relentless Pursuit | Combat | 2 | Scaffolded eligibility gating (disciplines: `pot`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101595` | Relentless Reaper | Combat | 3 | Scaffolded eligibility gating (disciplines: `thn for`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101608` | Resilience | Combat | 2 | Scaffolded eligibility gating (disciplines: `for`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101626` | Revelation of Wrath | Combat | 2 | Scaffolded eligibility gating (disciplines: `ser`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101635` | Righteous Aura | Combat | 1 | Scaffolded eligibility gating (clan: `Salubri antitribu`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101636` | Rigor Mortis | Combat | 3 | Scaffolded eligibility gating (disciplines: `thn pre`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101637` | Riposte | Combat | 2 | Scaffolded eligibility gating (disciplines: `cel`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101646` | Rockheart | Combat | 3 | Scaffolded eligibility gating (disciplines: `vis tha`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101648` | Roll | Combat | 1 | Scaffolded eligibility gating (disciplines: `fli`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101649` | Rolling with the Punches | Combat | 2 | Scaffolded eligibility gating (disciplines: `for`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102215` | Roundhouse | Combat | 2 | Scaffolded eligibility gating (disciplines: `pot`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101669` | Sacrament of Carnage | Combat | 2 | Scaffolded eligibility gating (disciplines: `pot`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101678` | Sanguinary Wind | Combat | 2 | Scaffolded eligibility gating (disciplines: `cel`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101679` | Sanguine Entrapment | Combat | 2 | Scaffolded eligibility gating (disciplines: `cel qui`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101684` | Save Face | Combat | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101689` | Scattershot | Combat | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101693` | Scorpion Sting | Combat | 2 | Scaffolded eligibility gating (disciplines: `ani`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101694` | Scorpion's Touch | Combat | 2 | Scaffolded eligibility gating (disciplines: `qui`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101696` | Scourge of Alecto | Combat | 2 | Scaffolded eligibility gating (disciplines: `cel pre`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102260` | Sculpt the Flesh | Combat | 2 | Scaffolded eligibility gating (disciplines: `pro`, clan: `Tzimisce`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101714` | Selective Silence | Combat | 2 | Scaffolded eligibility gating (disciplines: `qui`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101727` | Serpent's Numbing Kiss | Combat | 2 | Scaffolded eligibility gating (disciplines: `pre ser`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101735` | Shadow Body | Combat | 2 | Scaffolded eligibility gating (disciplines: `obt`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101738` | Shadow Feint | Combat | 2 | Scaffolded eligibility gating (disciplines: `cel obf`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101742` | Shadow Parasite | Combat | 2 | Scaffolded eligibility gating (disciplines: `obt`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102305` | Shadow Shift | Combat | 2 | Scaffolded eligibility gating (disciplines: `obl`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101744` | Shadow Step | Combat | 2 | Scaffolded eligibility gating (disciplines: `obt`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101745` | Shadow Strike | Combat | 2 | Scaffolded eligibility gating (disciplines: `obt`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101741` | Shadow of the Wolf | Combat | 2 | Scaffolded eligibility gating (disciplines: `pro`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101756` | Shared Strength | Combat | 2 | Scaffolded eligibility gating (disciplines: `for`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101760` | Shattering Blow | Combat | 2 | Scaffolded eligibility gating (disciplines: `pot`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101770` | Shotgun Ritual | Combat | 2 | Scaffolded eligibility gating (disciplines: `tha`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101771` | Shoulder Drop | Combat | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101778` | Side Strike | Combat | 2 | Scaffolded eligibility gating (disciplines: `cel`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101779` | Sideslip | Combat | 2 | Scaffolded eligibility gating (disciplines: `cel`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101782` | Silence of Death | Combat | 2 | Scaffolded eligibility gating (disciplines: `qui`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101795` | Skin Trap | Combat | 2 | Scaffolded eligibility gating (disciplines: `vic`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101790` | Skin of Night | Combat | 2 | Scaffolded eligibility gating (disciplines: `for`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101791` | Skin of Rock | Combat | 2 | Scaffolded eligibility gating (disciplines: `for`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101793` | Skin of the Adder | Combat | 2 | Scaffolded eligibility gating (disciplines: `ser`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101798` | Slam | Combat | 2 | Scaffolded eligibility gating (disciplines: `pot`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101812` | Smite | Combat | 1 | Scaffolded eligibility gating (disciplines: `ven`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101817` | Soak | Combat | 2 | Scaffolded eligibility gating (disciplines: `for`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101825` | Song in the Dark | Combat | 2 | Scaffolded eligibility gating (disciplines: `ani`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101827` | Song of Serenity | Combat | 2 | Scaffolded eligibility gating (disciplines: `ani`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101829` | Soul Burn | Combat | 2 | Scaffolded eligibility gating (disciplines: `tha`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102340` | Soulgrinder | Combat | 2 | Scaffolded eligibility gating (disciplines: `pot tha`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101847` | Spirit Claws | Action / Combat | 3 | Scaffolded eligibility gating (type: `action`, disciplines: `pro spi`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101851` | Spiritual Guidance | Combat | 1 | Scaffolded eligibility gating (clan: `Giovanni`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101852` | Spiritual Intervention | Combat | 2 | Scaffolded eligibility gating (disciplines: `nec`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101859` | Staredown | Combat | 2 | Scaffolded eligibility gating (disciplines: `pre`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101861` | Starvation of Marena | Combat | 2 | Scaffolded eligibility gating (disciplines: `vic`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101869` | Steely Tenacity | Action / Combat | 3 | Scaffolded eligibility gating (type: `action`, disciplines: `ani dom qui`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101871` | Still the Mortal Flesh | Combat | 2 | Scaffolded eligibility gating (disciplines: `dom`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101874` | Stone Quills | Combat | 3 | Scaffolded eligibility gating (disciplines: `vis tha`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101876` | Stonestrength | Combat | 3 | Scaffolded eligibility gating (disciplines: `vis tha`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101882` | Street Cred | Combat | 2 | Scaffolded eligibility gating (disciplines: `pot`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101883` | Strength of the Bear | Combat | 3 | Scaffolded eligibility gating (disciplines: `spi ani`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101885` | Strike at the True Flesh | Combat | 2 | Scaffolded eligibility gating (disciplines: `qui`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101888` | Stunt Cycle | Combat | 2 | Scaffolded eligibility gating (disciplines: `pot`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101889` | Stutter-Step | Combat | 2 | Scaffolded eligibility gating (disciplines: `cel`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101905` | Superior Mettle | Combat | 2 | Scaffolded eligibility gating (disciplines: `for`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101918` | Swoop | Combat | 1 | Scaffolded eligibility gating (disciplines: `fli`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101921` | Sword of the Righteous | Combat | 3 | Scaffolded eligibility gating (disciplines: `val ani`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101923` | Sympathetic Agony | Combat | 2 | Scaffolded eligibility gating (disciplines: `chi for`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101934` | Taming the Beast | Combat | 3 | Scaffolded eligibility gating (type: `reaction`, disciplines: `abo`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101938` | Target Hand | Combat | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101939` | Target Head | Combat | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101940` | Target Leg | Combat | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101941` | Target Retainer | Combat | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101942` | Target Vitals | Combat | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101944` | Taste of Death | Combat | 2 | Scaffolded eligibility gating (disciplines: `qui`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101950` | Telepathic Tracking | Combat | 2 | Scaffolded eligibility gating (disciplines: `aus`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101960` | Terror Frenzy | Combat | 2 | Scaffolded eligibility gating (disciplines: `ani`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100164` | The Black Beast | Combat | 1 | Scaffolded eligibility gating (clan: `Salubri antitribu`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100507` | The Death of My Conscience | Combat | 2 | Scaffolded eligibility gating (disciplines: `pot`, bloodCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101023` | The Jones | Combat | 2 | Scaffolded eligibility gating (disciplines: `ser`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101044` | The Khabar: Honor | Combat | 1 | Scaffolded eligibility gating (clan: `Banu Haqim`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101966` | Theft of Vitae | Combat | 2 | Scaffolded eligibility gating (disciplines: `tha`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101970` | Thin Blood | Combat | 2 | Scaffolded eligibility gating (disciplines: `qui`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101976` | Thoughts Betrayed | Combat | 2 | Scaffolded eligibility gating (disciplines: `dom`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101979` | Three's a Crowd | Combat | 1 | Scaffolded eligibility gating (clan: `Blood Brother`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101982` | Thrown Gate | Combat | 2 | Scaffolded eligibility gating (disciplines: `pot`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101983` | Thrown Sewer Lid | Combat | 2 | Scaffolded eligibility gating (disciplines: `pot`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101988` | Tongue of the Serpent | Combat | 2 | Scaffolded eligibility gating (disciplines: `ser`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101991` | Toreador's Bane | Combat | 3 | Scaffolded eligibility gating (disciplines: `mel pre`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101992` | Torment the Soul | Combat | 2 | Scaffolded eligibility gating (disciplines: `nec`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101995` | Torrent | Combat | 2 | Scaffolded eligibility gating (disciplines: `cel`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101996` | Tortured Confession | Combat | 1 | Scaffolded eligibility gating (bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102283` | Touch of Oblivion | Combat | 2 | Scaffolded eligibility gating (disciplines: `obl`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102262` | Touch of Valeren | Action / Combat | 3 | Scaffolded eligibility gating (type: `action`, disciplines: `for`, clan: `Salubri`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102003` | Tracker's Mark | Combat | 1 | Scaffolded eligibility gating (clan: `Salubri antitribu`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102008` | Tranquility | Combat | 2 | Scaffolded eligibility gating (disciplines: `dom`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102362` | Tranquility Shield | Combat | 2 | Scaffolded eligibility gating (disciplines: `for`, clan: `Salubri`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102012` | Trap | Combat | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102051` | Twisting the Knife | Combat | 2 | Scaffolded eligibility gating (disciplines: `pot`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102054` | Typhonic Beast | Combat | 3 | Scaffolded eligibility gating (disciplines: `pot ser`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102060` | Undead Persistence | Combat | 2 | Scaffolded eligibility gating (disciplines: `for`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102061` | Undead Strength | Combat | 2 | Scaffolded eligibility gating (disciplines: `pot`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102068` | Undying Tenacity | Combat | 2 | Scaffolded eligibility gating (disciplines: `for`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102071` | Unflinching Persistence | Combat | 2 | Scaffolded eligibility gating (disciplines: `for`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102072` | Unholy Penance | Combat | 2 | Scaffolded eligibility gating (disciplines: `pre`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102083` | Up Yours! | Combat | 1 | Scaffolded eligibility gating (bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102089` | Vampiric Speed | Combat | 2 | Scaffolded eligibility gating (disciplines: `cel`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102090` | Vanish from the Mind's Eye | Combat | 2 | Scaffolded eligibility gating (disciplines: `obf`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102091` | Vascular Explosion | Combat | 2 | Scaffolded eligibility gating (disciplines: `qui`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102106` | Vengeance of Samiel | Combat | 3 | Scaffolded eligibility gating (disciplines: `val pot`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102127` | Vitae Block | Combat | 3 | Scaffolded eligibility gating (disciplines: `obe ani`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102266` | Voracious Vermin | Combat | 2 | Scaffolded eligibility gating (disciplines: `ani`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102139` | Walk of Flame | Combat | 2 | Scaffolded eligibility gating (disciplines: `tha`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102347` | Wall of Filth | Combat | 2 | Scaffolded eligibility gating (disciplines: `pro tha`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102161` | Wave of Lethargy | Combat | 2 | Scaffolded eligibility gating (disciplines: `qui`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102163` | Weakness | Combat | 2 | Scaffolded eligibility gating (disciplines: `qui`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102164` | Weather Control | Combat | 2 | Scaffolded eligibility gating (disciplines: `tha`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102169` | Weighted Walking Stick | Combat | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102171` | Well-Aimed Car | Combat | 2 | Scaffolded eligibility gating (disciplines: `pot`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102177` | Whistling Up the Beast | Combat | 3 | Scaffolded eligibility gating (type: `reaction`, disciplines: `abo`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102185` | Wind Dance | Combat | 2 | Scaffolded eligibility gating (disciplines: `tha`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102188` | Withering | Combat | 3 | Scaffolded eligibility gating (disciplines: `thn ani`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102190` | Wolf Claws | Combat | 2 | Scaffolded eligibility gating (disciplines: `pro`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102208` | Zip Gun | Combat | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102373` | Chave de Bra\u00e7o | Combat | 2 | Scaffolded eligibility gating (disciplines: `pot`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102381` | H\u00e1lito Negro | Combat | 2 | Scaffolded eligibility gating (disciplines: `obl tha`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102385` | Meia Lua | Combat | 2 | Scaffolded eligibility gating (disciplines: `cel pot`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |

</details>


<details>
<summary>Equipment — 161 unfinished cards (source: StandardCardsEquipment.java)</summary>

Source: [StandardCardsEquipment.java](../vtes-engine/src/main/java/net/vekn/vtes/cards/StandardCardsEquipment.java)

| ID | Card | Type | Actions | Current Behavior | Status |
|---|---|---|---:|---|---|
| `100032` | AK-47 | Equipment | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `5`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100024` | Agate Talisman | Equipment | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100045` | Ambulance | Equipment | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100048` | Amulet of Temporal Perception | Equipment | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100053` | Anarch Manifesto, An | Equipment | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100086` | Argent Baton | Equipment | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100107` | Assault Rifle | Equipment | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `5`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100127` | Baleful Doll | Equipment | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `nec`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100130` | Bang Nakh \u2014 Tiger's Claws | Equipment | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100133` | Banshee Ironwail | Equipment | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100137` | Baseball Bat | Equipment | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100139` | Bastard Sword | Equipment | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100152` | Beretta 9mm | Equipment | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100166` | Black Gloves | Equipment | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100175` | Blade of Bellona | Equipment | 1 | Scaffolded eligibility gating (type: `action`, clan: `Salubri antitribu`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100176` | Blade of Enoch | Equipment | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100209` | Blood Shield | Equipment | 1 | Scaffolded eligibility gating (type: `action`, clan: `Osebo`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100212` | Blood Tears of Kephran | Equipment | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100223` | Bloodstone | Equipment | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100226` | Blow Torch | Equipment | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100229` | Body Bag | Equipment | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100233` | Bomb | Equipment | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100243` | Bowl of Convergence | Equipment | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100246` | Brass Knuckles | Equipment | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100267` | Bundi | Equipment | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100287` | Camera Phone | Equipment | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100291` | Canopic Jar | Equipment | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `ser`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100306` | Catacombs | Equipment | 1 | Scaffolded eligibility gating (type: `action`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100317` | Chainsaw | Equipment | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100319` | Chalice of Kinship | Equipment | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100325` | Changeling Skin Mask | Equipment | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100361` | Cloak of the Abalone | Equipment | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100373` | Codex of the Damned | Equipment | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100374` | Codex of the Edenic Groundskeepers | Equipment | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100379` | Combat Shotgun | Equipment | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100394` | Concoction of Vitality | Equipment | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100422` | Cooler | Equipment | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100487` | Dagger | Equipment | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100499` | Dartmoor, England | Equipment | 1 | Scaffolded eligibility gating (type: `action`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100516` | Deer Rifle | Equipment | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100520` | Delivery Truck | Equipment | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100529` | Desert Eagle | Equipment | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100591` | Drum of Xipe Totec | Equipment | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100627` | Elixir of Distillation | Equipment | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100641` | Enchanted Marionette | Equipment | 1 | Scaffolded eligibility gating (type: `action`, clan: `Malkavian antitribu`, poolCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102238` | Enhanced Coagulant | Equipment | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100678` | Eye of Hazimel | Equipment | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100720` | Femur of Toomler | Equipment | 1 | Scaffolded eligibility gating (type: `action`, clan: `Tzimisce`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100739` | Flak Jacket | Equipment | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100742` | Flamethrower | Equipment | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `4`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100743` | Flaming Candle | Equipment | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100745` | Flash Grenade | Equipment | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100754` | Foldable Machine Gun | Equipment | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100810` | Garrote | Equipment | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100811` | Gas-Powered Chainsaw | Equipment | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100847` | Gran Madre di Dio, Italy | Equipment | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100857` | Grenade | Equipment | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100865` | Guarded Rubrics | Equipment | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100882` | Hand of Conrad | Equipment | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100898` | Hawg | Equipment | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100903` | Heart of Nizchetus | Equipment | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100909` | Helicopter | Equipment | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100930` | Highway Haven: RV | Equipment | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101007` | IR Goggles | Equipment | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100964` | Improvised Flamethrower | Equipment | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100972` | Incriminating Videotape | Equipment | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100989` | Inscription | Equipment | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `tha`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101002` | Inveraray, Scotland | Equipment | 1 | Scaffolded eligibility gating (type: `action`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101014` | Ivory Bow | Equipment | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101020` | Jar of Skin Eaters | Equipment | 1 | Scaffolded eligibility gating (type: `action`, clan: `Tremere / Tremere antitribu`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101025` | Joumlon's Axe | Equipment | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101026` | Journal of Hrorsh | Equipment | 1 | Scaffolded eligibility gating (type: `action`, clan: `Salubri`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101032` | Kali's Fang | Equipment | 1 | Scaffolded eligibility gating (type: `action`, clan: `Banu Haqim`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101033` | Karavalanisha Vrana | Equipment | 1 | Scaffolded eligibility gating (type: `action`, clan: `Ravnos`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101035` | Kaymakli Fragment | Equipment | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101037` | Kduva's Mask | Equipment | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101039` | Kerrie | Equipment | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101040` | Kevlar Vest | Equipment | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101065` | Kpist m/45 | Equipment | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101080` | Learjet | Equipment | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101081` | Leather Jacket | Equipment | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101106` | Light Intensifying Goggles | Equipment | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101114` | Living Manse | Equipment | 1 | Scaffolded eligibility gating (type: `action`, clan: `Tzimisce`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101115` | Living Wood Staff | Equipment | 1 | Scaffolded eligibility gating (type: `action`, clan: `Avenger`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101117` | Local 1111 | Equipment | 1 | Scaffolded eligibility gating (type: `action`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101135` | Lyndhurst Estate, New York | Equipment | 1 | Scaffolded eligibility gating (type: `action`, bloodCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101168` | Mark V | Equipment | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101174` | Martinelli's Ring | Equipment | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101190` | Meat Cleaver | Equipment | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101191` | Meat Hook | Equipment | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101232` | Mokol\u00e9 Blood | Equipment | 1 | Scaffolded eligibility gating (type: `action`, clan: `Ministry`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101240` | Monocle of Clarity | Equipment | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101252` | Mummy's Tongue | Equipment | 1 | Scaffolded eligibility gating (type: `action`, clan: `Ministry`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101287` | Nightstick | Equipment | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101289` | Nkishi | Equipment | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101328` | Orb of Ulain | Equipment | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101345` | Palatial Estate | Equipment | 1 | Scaffolded eligibility gating (type: `action`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101398` | Phased Motion Detector | Equipment | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101400` | Pier 13, Port of Baltimore | Equipment | 1 | Scaffolded eligibility gating (type: `action`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101408` | Poker | Equipment | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101409` | Polaris Coach | Equipment | 1 | Scaffolded eligibility gating (type: `action`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101427` | Powder of Rigidity | Equipment | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101656` | RPG Launcher | Equipment | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101596` | Reliquary: Akunanse Remains | Equipment | 1 | Scaffolded eligibility gating (type: `action`, clan: `Akunanse`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101597` | Reliquary: Biague | Equipment | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101598` | Reliquary: Shango Remains | Equipment | 1 | Scaffolded eligibility gating (type: `action`, clan: `Banu Haqim`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101599` | Reliquary: Trinket | Equipment | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102359` | Righteous Blade | Equipment | 1 | Scaffolded eligibility gating (type: `action`, clan: `Salubri`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102243` | Ritual Goblet | Equipment | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101643` | Ritual Scalpel | Equipment | 1 | Scaffolded eligibility gating (type: `action`, clan: `Nagaraja`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101655` | Rowan Ring | Equipment | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101658` | Ruins of Ceoris | Equipment | 1 | Scaffolded eligibility gating (type: `action`, clan: `Tremere antitribu`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101660` | Ruins of Villers Abbey, Belgium | Equipment | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101670` | Sacr\u00e9-C\u0153ur Cathedral, France | Equipment | 1 | Scaffolded eligibility gating (type: `action`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101676` | San Lorenzo de El Escorial, Spain | Equipment | 1 | Scaffolded eligibility gating (type: `action`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101677` | San Nicol\u00e1s de los Servitas | Equipment | 1 | Scaffolded eligibility gating (type: `action`, clan: `Lasombra`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101682` | Saturday-Night Special | Equipment | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101685` | Sawed-Off Shotgun | Equipment | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101703` | Seal of Veddartha | Equipment | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101715` | Sengir Dagger | Equipment | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101732` | Shaal Fragment | Equipment | 1 | Scaffolded eligibility gating (type: `action`, clan: `Harbinger of Skulls`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101733` | Shackles of Enkidu | Equipment | 1 | Scaffolded eligibility gating (type: `action`, clan: `Gangrel`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101767` | Shilmulo Tarot | Equipment | 1 | Scaffolded eligibility gating (type: `action`, clan: `Ravnos`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101785` | Sire's Index Finger | Equipment | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101814` | Smoke Grenade | Equipment | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101816` | Sniper Rifle | Equipment | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101832` | Soul Gem of Etrius | Equipment | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101846` | Spike-Thrower | Equipment | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101860` | Starshell Grenade Launcher | Equipment | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101872` | Stolen Police Cruiser | Equipment | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101891` | Submachine Gun | Equipment | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `4`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101919` | Sword of Judgment | Equipment | 1 | Scaffolded eligibility gating (type: `action`, clan: `Brujah antitribu`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101920` | Sword of Nuln | Equipment | 1 | Scaffolded eligibility gating (type: `action`, clan: `Tremere`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101922` | Sword of Troile | Equipment | 1 | Scaffolded eligibility gating (type: `action`, clan: `Brujah`, poolCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102261` | Sword of the Archangel | Equipment | 1 | Scaffolded eligibility gating (type: `action`, clan: `Salubri`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101931` | Talbot's Chainsaw | Equipment | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101932` | Talith | Equipment | 1 | Scaffolded eligibility gating (type: `action`, clan: `Ravnos`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101936` | Tapestry of Blood | Equipment | 1 | Scaffolded eligibility gating (type: `action`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100063` | The Ancestor's Talisman | Equipment | 1 | Scaffolded eligibility gating (type: `action`, clan: `Banu Haqim`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100071` | The Ankara Citadel, Turkey | Equipment | 1 | Scaffolded eligibility gating (type: `action`, clan: `Tremere`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100239` | The Book of Going Forth by Night | Equipment | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100448` | The Crimson Sentinel | Equipment | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100474` | The Crusader Sword | Equipment | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101681` | The Sargon Fragment | Equipment | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101781` | The Signet of King Saul | Equipment | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101962` | The Textbook Damnation | Equipment | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101985` | Tinglestripe | Equipment | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `myt`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102015` | Treasured Samadji | Equipment | 1 | Scaffolded eligibility gating (type: `action`, clan: `Ravnos`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102078` | Unlicensed Taxicab | Equipment | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102102` | Veneficorum Artum Sanguis | Equipment | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102114` | Vial of Elder Vitae | Equipment | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102115` | Vial of Garou Blood | Equipment | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102162` | Waxen Poetica | Equipment | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102170` | Weirding Stone | Equipment | 1 | Scaffolded eligibility gating (type: `action`, clan: `Tzimisce`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102179` | White Phosphorus Grenade | Equipment | 1 | Scaffolded eligibility gating (type: `action`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102184` | Winchester Mansion | Equipment | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102192` | Wooden Stake | Equipment | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102196` | Writ of Acceptance | Equipment | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102203` | Zaire River Ferry | Equipment | 1 | Scaffolded eligibility gating (type: `action`, clan: `Lasombra`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102384` | Lambreta | Equipment | 1 | Scaffolded eligibility gating (type: `action`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102391` | Vial of Zapathasura's Vitae | Equipment | 1 | Scaffolded eligibility gating (type: `action`, clan: `Ravnos`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |

</details>


<details>
<summary>Events & Others — 57 unfinished cards (source: StandardCardsEventsAndOthers.java)</summary>

Source: [StandardCardsEventsAndOthers.java](../vtes-engine/src/main/java/net/vekn/vtes/cards/StandardCardsEventsAndOthers.java)

| ID | Card | Type | Actions | Current Behavior | Status |
|---|---|---|---:|---|---|
| `100007` | Abjure | Power | 1 | Scaffolded eligibility gating (disciplines: `red`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100011` | Absimiliard's Army | Event | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100074` | Anthelios, The Red Star | Event | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100148` | Becoming of Ennoia | Event | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100198` | Blood Cult Awareness Network | Event | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100215` | Blood Trade | Event | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100217` | Blood Weakens | Event | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100248` | Break the Code | Event | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100322` | Champion | Power | 1 | Scaffolded eligibility gating (type: `reaction`, disciplines: `def`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100409` | Conquest of Humanity | Event | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100551` | Discern | Power | 1 | Scaffolded eligibility gating (type: `reaction`, disciplines: `jud`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100575` | Donate | Power | 3 | Scaffolded eligibility gating (type: `modifier/reaction`, disciplines: `mar`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100577` | Dr. Marisa Fletcher, CDC | Event | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100581` | Dragonbound | Event | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100612` | Edge Explosion | Event | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100709` | FBI Special Affairs Division | Event | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100695` | Fall of the Camarilla | Event | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100696` | Fall of the Sabbat | Event | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100764` | Foresee | Power | 1 | Scaffolded eligibility gating (disciplines: `viz`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100796` | Fueled by Heart's Blood | Event | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100919` | Hide | Power | 2 | Scaffolded eligibility gating (type: `modifier/reaction`, disciplines: `inn`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100944` | Hunger Moon | Event | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100953` | Illuminate | Power | 1 | Scaffolded eligibility gating (disciplines: `inn`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100970` | Inconnu Tutelage | Event | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100991` | Inspire | Power | 1 | Scaffolded eligibility gating (type: `action`, disciplines: `inn`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101305` | NRA PAC | Event | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101306` | NSA Trio | Event | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101265` | Narrow Minds | Event | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101285` | Nightmares upon Nightmares | Event | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101420` | Port Authority | Event | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101492` | Project | Power | 1 | Scaffolded eligibility gating (type: `modifier`, disciplines: `mar`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101557` | React with Conviction | Conviction | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101566` | Recalled to the Founder | Event | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101592` | Rejuvenate | Power | 1 | Scaffolded eligibility gating (type: `action`, disciplines: `def`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101611` | Respire | Power | 2 | Scaffolded eligibility gating (type: `action`, disciplines: `red`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101614` | Restricted Vitae | Event | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101639` | Rise of the Nephtali | Event | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101697` | Scourge of the Enochians | Event | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101705` | Second Sight | Conviction | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101752` | Shame | Power | 1 | Scaffolded eligibility gating (disciplines: `red`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101886` | Strike with Conviction | Conviction | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101908` | Surge | Power | 2 | Scaffolded eligibility gating (type: `reaction`, disciplines: `ven`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100163` | The Bitter and Sweet Story | Event | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100781` | The Fourth Cycle | Event | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101279` | The New Inquisition | Event | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101640` | The Rising | Event | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101807` | The Slow Withering | Event | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102057` | The Uncoiling | Event | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102079` | The Unmasking | Event | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101974` | Thirst | Event | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101994` | Torpid Blood | Event | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102085` | Urban Jungle | Event | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102095` | Veil of Darkness | Event | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102120` | Vigilance | Power | 2 | Scaffolded eligibility gating (type: `modifier/reaction`, disciplines: `jud`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102136` | Waiting Game | Event | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102178` | White Nights Massacre | Event | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102194` | Wormwood | Event | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |

</details>


<details>
<summary>Masters — 503 unfinished cards (source: StandardCardsMasters.java)</summary>

Source: [StandardCardsMasters.java](../vtes-engine/src/main/java/net/vekn/vtes/cards/StandardCardsMasters.java)

| ID | Card | Type | Actions | Current Behavior | Status |
|---|---|---|---:|---|---|
| `100012` | Absolution of the Diabolist | Master | 1 | Scaffolded eligibility gating (poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100015` | Academic Hunting Ground | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Tremere`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100017` | Achilles' Heel | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Blood Brother`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100018` | Aching Beauty | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Toreador`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100019` | Acquired Ventrue Assets | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Giovanni`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100025` | Agent of Power | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100026` | Aggressive Tactics | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100035` | Al's Army Apparatus | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Brujah`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100037` | Alamut | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Banu Haqim`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100041` | Alvusia | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Tremere`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100049` | Amusement Park Hunting Ground | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Brujah antitribu`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100050` | Anachronism | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100054` | Anarch Railroad | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100055` | Anarch Revolt | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100058` | Anarch Troublemaker | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100061` | Ancestor Spirit | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100067` | Angel of Berlin | Master | 1 | Scaffolded eligibility gating (`assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100073` | Antediluvian Awakening | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100081` | Arcane Library | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Tremere`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100082` | Arcanum Chapterhouse, Alexandria | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100085` | Archon Investigation | Master | 1 | Scaffolded eligibility gating (poolCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100095` | Art Museum | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Toreador`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100101` | Artistically Inept | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Brujah`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100106` | Ashur Tablets | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100108` | Asylum Hunting Ground | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Malkavian`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100120` | Aye | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100126` | Backways | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Gangrel`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100136` | Base Hunting Ground | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Osebo`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100140` | Bastille Opera House | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100141` | Battle Frenzy | Master | 1 | Scaffolded eligibility gating (clan: `Osebo`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100143` | Bay and Howl | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Gangrel antitribu`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100156` | Betrayer | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102287` | Biotech Company Hunting Ground | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Hecata`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100165` | Black Forest Base | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102351` | Black Market Cache | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Ravnos`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100178` | Bleeding the Vine | Master | 1 | Scaffolded eligibility gating (poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100181` | Blessed Resilience | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100184` | Blessing of the Beast | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Ahrimane`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100186` | Blessings of the Loa | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Samedi`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100188` | Blind Spot | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100196` | Blood Buff | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Blood Brother`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100199` | Blood Doll | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100207` | Blood Puppy | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100216` | Blood Turnip | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100221` | Blooding by the Code | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Salubri antitribu`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100242` | Bounty | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `X`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100245` | Brainwash | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100247` | Bravo | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100258` | Brothers Grimm | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100260` | Brujah Debate | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Brujah`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100261` | Brujah Frenzy | Master | 1 | Scaffolded eligibility gating (`assignable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100268` | Burden the Mind | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100269` | Bureaucratic Overload | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102311` | Burial Site Hunting Ground | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100275` | Cadet | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100277` | Cairo Int'l Airport | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102269` | Camarilla Conclave | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100288` | Campground Hunting Ground | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Gangrel antitribu`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100292` | Capitalist | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102298` | Cappadocian Crypt | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Hecata`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100297` | Carfax Abbey | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100299` | Carnivale | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100302` | Carthage Remembered | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Brujah`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100303` | Carver's Meat Packing and Storage | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100310` | Cavalier | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100311` | Cave of Apples | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Ministry`, poolCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100314` | Census Taker | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100315` | Centralized Background Check | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100326` | Chanjelin Ward | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Kiasyd`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100327` | Channel 10 | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100329` | Chantry | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Tremere`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100332` | Charisma | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100339` | Children of Osiris | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100347` | Church of the Order of St. Blaise | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100351` | City Gangrel Connections | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Gangrel antitribu`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100366` | Club Illusion | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100367` | Club Zombie | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `4`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100372` | Code of Samiel | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Salubri antitribu`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100383` | Command Performance | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Daughter of Cacophony`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100385` | Communal Haven: Cathedral | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100386` | Communal Haven: Temple | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100402` | Conductor | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Daughter of Cacophony`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100407` | Conniver | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100419` | Contingency Planning | Master | 1 | Scaffolded eligibility gating (poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100420` | Contract | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100421` | Convergence | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Pander`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100424` | Coroner's Contact | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100425` | Corporal Reservoir | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100426` | Corporate Hunting Ground | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Ventrue antitribu`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100438` | Cracking the Wall | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Malkavian antitribu`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100442` | Creep Show | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100444` | Creepshow Casino | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100445` | Crematorium | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Harbinger of Skulls`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100480` | Cultivated Blood Shortage | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100482` | Curmudgeon | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100483` | Curse of Nitocris | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102313` | Cursed Abattoir | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100485` | Dabbler | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100491` | Danse Macabre | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100493` | Dark Influences | Master | 1 | Scaffolded eligibility gating (poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102299` | Dead Pool | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Lasombra`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100506` | Deal with the Devil | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100522` | Demonstration | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Ventrue antitribu`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100526` | Depravity | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100533` | Detection | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100535` | Development | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100546` | Dirty Contract | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Samedi`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100548` | Dis Pater | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Giovanni`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100574` | Dominion | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100588` | Dreams of the Sphinx | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100590` | Drop Point Network | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100594` | Dummy Corporation | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100541` | D\u00eda de los Muertos | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100606` | Ebony Fox Hunt | Master | 1 | Scaffolded eligibility gating (poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100609` | Ecoterrorists | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Gangrel`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100629` | Elysian Fields | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Lasombra`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100630` | Elysium: Sforzesco Castle | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100631` | Elysium: The Arboretum | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100632` | Elysium: The Palace of Versailles | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100636` | Emergency Preparations | Master | 1 | Scaffolded eligibility gating (`assignable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100646` | Ennoia's Theater | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Gangrel / Gangrel antitribu`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100654` | Ephor | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Ventrue`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100662` | Esgrima | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100676` | Extremis Boon | Master | 1 | Scaffolded eligibility gating (`assignable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100691` | Failsafe | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100698` | Fame | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102289` | Family Gathering | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Hecata`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100710` | Fear of Mekhet | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100721` | Feral Spirit | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100722` | Ferraille | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Ministry`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100723` | Festivo dello Estinto | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100724` | Fetish Club Hunting Ground | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Toreador antitribu`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100728` | Filchware's Pawn Shop | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100740` | Flames of Insurrection | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102354` | Fleshforge Chamber | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Tzimisce`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100766` | Forest of Shadows | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Malkavian`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100775` | Fortschritt Library | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100777` | Fortune Teller Shop | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Ravnos`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102323` | Forward Momentum | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100779` | Foundation Exhibit | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Toreador antitribu`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100785` | Fragment of the Book of Nod | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100787` | Framing an Ancient Grudge | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Ventrue antitribu`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100791` | Frenzy | Master | 1 | Scaffolded eligibility gating (`assignable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100793` | From a Sinking Ship | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100794` | Frontal Assault | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100798` | Galaric's Legacy | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100799` | Gambit Accepted | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100800` | Game of Malkav | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Malkavian`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100803` | Gang Territory | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Brujah antitribu`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100805` | Gangrel Conspiracy | Master | 1 | Scaffolded eligibility gating (clan: `Gangrel antitribu`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100807` | Gangrel Revel | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Gangrel`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100809` | Garibaldi-Meucci Museum | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100824` | Giant's Blood | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100826` | Gift of Experience | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100830` | Giovanni Discrimination | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100831` | Gird Minions | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100837` | Glass Walker Pact | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Giovanni`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100839` | Glutton | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Ishtarri`, poolCost: `X`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100842` | Golconda: Inner Peace | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100843` | Goodnight, Sweet Prince | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Ravnos`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100848` | Grand Temple of Set | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Ministry`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100853` | Great Symposium | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Kiasyd`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100860` | Grooming the Prot\u00e9g\u00e9 | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100866` | Guardian Angel | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100869` | Guide and Mentor | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100870` | Guinea-Bissau Carnival | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100871` | Gurchon Hall | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100872` | Guru | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100876` | Hackerspace | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100880` | Hand Contract | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100883` | Hanging Fermata | Master | 1 | Scaffolded eligibility gating (clan: `Daughter of Cacophony`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100884` | Haqim's Law: Judgment | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Banu Haqim`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102226` | Haqim's Law: Retribution | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Banu Haqim`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100895` | Haven Affinity | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Tzimisce`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100897` | Haven Uncovered | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100906` | Heartblood of the Clan | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Banu Haqim`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100908` | Heidelberg Castle, Germany | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100926` | High Museum of Art, Atlanta | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100938` | Hospital Food | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100939` | Hostile Takeover | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Ventrue`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100940` | Houngan | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Samedi`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100942` | House of Sorrow | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100943` | Humanitas | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100951` | Illegal Search and Seizure | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100967` | In Memory of the Two Lands | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100968` | Inbase Discotek, Frankfurt | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100969` | Inceptor | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100975` | Infamous Insurgent | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100976` | Infamous Warlock | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100979` | Infernal Pact | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Tremere antitribu`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100984` | Information Highway | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100985` | Information Network | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Nosferatu antitribu`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100993` | Instability | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100996` | Institution Hunting Ground | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Malkavian antitribu`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100997` | Insurance Scam | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101000` | Into the Fire | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101012` | Ishtarri Warlord | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Ishtarri`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101013` | Island of Yiaros | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Ventrue`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101019` | Jake Washington | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101024` | Joseph Pander | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Pander`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101030` | Jungle Hunting Ground | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Akunanse`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101067` | KRCG News Radio | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101036` | Kaymakli Nightmares | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101048` | Khobar Towers, Al-Khubar | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Ministry`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101054` | Kindred Society Games | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Toreador`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101059` | King's Rising | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101060` | Kingston Penitentiary, Ontario | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `4`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101068` | Kumpania | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Ravnos`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101074` | Last Stand | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `6`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101076` | Lazarene Inquisitor | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Harbinger of Skulls`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101078` | Leadership Vacuum | Master | 1 | Scaffolded eligibility gating (`assignable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101084` | Left for Dead | Master | 1 | Scaffolded eligibility gating (`assignable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101086` | Legacy of Caine | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101091` | Legendary Vampire | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101095` | Lesser Boon | Master | 1 | Scaffolded eligibility gating (`assignable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101097` | Letter from Vienna | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101100` | Libertas | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101102` | Library Hunting Ground | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Tzimisce`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101103` | Life Boon | Master | 1 | Scaffolded eligibility gating (`assignable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101104` | Life in the City | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101108` | Lilith's Blessing | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101112` | Liquidation | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101120` | London Evening Star, Tabloid Newspaper | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101121` | Loner | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101133` | Lupine Assault | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101136` | Maabara | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Harbinger of Skulls`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101139` | Madness Network | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Malkavian`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101140` | Madness of the Bard | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Malkavian`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101145` | Major Boon | Master | 1 | Scaffolded eligibility gating (`assignable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101150` | Malkavian Dementia | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101151` | Malkavian Derangement: Alternate Personality | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101152` | Malkavian Derangement: Paranoia | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101153` | Malkavian Game | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Malkavian antitribu`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101155` | Malkavian Prank | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Malkavian`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101158` | Malkavian Time Auction | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Malkavian`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101163` | Mapatano Utando | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Akunanse`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101171` | Market Square | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Banu Haqim`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101183` | Masquerade Endangered | Master | 1 | Scaffolded eligibility gating (`assignable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101189` | Mbare Market, Harare | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102252` | Meditative Grove | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Salubri`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101198` | Memories of Mortality | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101207` | Metro Underground | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101210` | Millicent Smith, Puritan Vampire Hunter | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101219` | Minor Boon | Master | 1 | Scaffolded eligibility gating (`assignable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101228` | Mistrust | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102241` | Mithraic Cultist | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101229` | Mob Connections | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102242` | Mobile HQ, Operation Antigen | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101237` | Momentum's Edge | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101238` | Monastery of Shadows | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101242` | Monster | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101243` | Morgue Hunting Ground | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Giovanni`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101253` | Mundane | Master | 1 | Scaffolded eligibility gating (`assignable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101277` | New Carthage | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Brujah`, poolCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101278` | New in Town | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101294` | Nocturn Theater | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101295` | Nod | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101298` | Nosferatu Hosting | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Nosferatu`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101300` | Nosferatu Kingdom | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Nosferatu antitribu`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101303` | Not to Be | Master | 1 | Scaffolded eligibility gating (poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101308` | Oath of Loyalty | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101311` | Obsession | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101326` | Opium Den | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Ministry`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101331` | Orun | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101335` | Out of Control | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101336` | Out of the Frying Pan | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101341` | Oxford University, England | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Brujah`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101344` | Palace Hunting Ground | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Guruhi`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101346` | Palla Grande | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Toreador antitribu`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101347` | Pallid | Master | 1 | Scaffolded eligibility gating (`assignable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101350` | Papillon | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101351` | Paragon | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Ventrue`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101352` | Paris Opera House | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Daughter of Cacophony`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101354` | Park Hunting Ground | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Ravnos`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101360` | Path of Death and the Soul | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101361` | Path of Evil Revelations | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101372` | Path of the Void | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101383` | Pentex\u2122 Loves You! | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101384` | Pentex\u2122 Subversion | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101388` | Perfectionist | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101394` | Personal Involvement | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101401` | Piper | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101403` | Playing for Keeps | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `X`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101404` | Poacher's Hunting Ground | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101410` | Police Department | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101415` | Political Hunting Ground | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Lasombra`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101416` | Political Seizure | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Lasombra`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101421` | Port Hunting Ground | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Ishtarri`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101430` | Power Structure | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Lasombra`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101431` | Powerbase: Barranquilla | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101432` | Powerbase: Berlin | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Ventrue`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101433` | Powerbase: Cape Verde | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Giovanni`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101434` | Powerbase: Chicago | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101435` | Powerbase: Los Angeles | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101436` | Powerbase: Luanda | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101437` | Powerbase: Madrid | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101438` | Powerbase: Mexico City | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101439` | Powerbase: Montreal | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102301` | Powerbase: Munich | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Hecata`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101440` | Powerbase: New York | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101441` | Powerbase: Rome | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101442` | Powerbase: Savannah | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101443` | Powerbase: Tshwane | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101444` | Powerbase: Washington, D.C. | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101445` | Powerbase: Z\u00fcrich | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101487` | Priority Contract | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Banu Haqim`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102334` | Privileged Position | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101497` | Prophecies of Gehenna | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101500` | Protected Resources | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101502` | Protracted Investment | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101504` | Proxy Kissed | Master | 1 | Scaffolded eligibility gating (clan: `Giovanni`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101520` | Purchase Pact | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101385` | P\u00e8re Lachaise, France | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101548` | Ravager | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Kiasyd`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101552` | Ravnos Cache | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Ravnos`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101553` | Ravnos Carnival | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Ravnos`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101564` | Rebel | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101569` | Recruitment | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101577` | Redeem the Lost Soul | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101580` | Redline | Master | 1 | Scaffolded eligibility gating (`assignable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101584` | Regarhagan's Hold | Master | 1 | Scaffolded eligibility gating (poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101586` | Regenerative Blood | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Samedi`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101587` | Regent | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101601` | Remover | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101607` | Research | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101619` | Retribution | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101647` | Rogue | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101659` | Ruins of Charizel | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Baali`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101654` | R\u00f6tschreck | Master | 1 | Scaffolded eligibility gating (`assignable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102257` | Saulot's Avenging Fist | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Salubri`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102258` | Saulot's Guiding Wisdom | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Salubri`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102259` | Saulot's Healing Touch | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Salubri`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101704` | Seattle Committee | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101707` | Secret Horde | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `X`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101710` | Secret Passage | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101711` | Secure Haven | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101719` | Sense Vibrations | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101726` | Sermon of Caine | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101729` | Servitor of Irad | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101748` | Shakar | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101749` | Shakar: the Hunt | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101753` | Shanty Town Hunting Ground | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Nosferatu antitribu`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101768` | Shock Troops | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `X`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101769` | Short-Term Investment | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101802` | Slave Auction | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101808` | Slum Hunting Ground | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Nosferatu`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101810` | Smear Campaign | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101811` | Smiling Jack, The Anarch | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101820` | Social Ladder | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101821` | Society Hunting Ground | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Toreador`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101822` | Society of Leopold | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101823` | Sociopath | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101841` | Special Report | Master | 1 | Scaffolded eligibility gating (`assignable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101842` | Specialization | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101849` | Spirit Summoning Chamber | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Tremere antitribu`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101855` | Spontaneous Power | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101862` | Static Virtue | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101868` | Steam Tunnels | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Nosferatu antitribu`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101877` | Storage Annex | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101878` | Storm Sewers | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Nosferatu`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101879` | Strained Vitae Supply | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101890` | Subdued by the Blood | Master | 1 | Scaffolded eligibility gating (`assignable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101893` | Succubus Club | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101904` | Sunset Strip, Hollywood | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101912` | Svadharma | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Ravnos`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101917` | Swiss Cut | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Giovanni`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101924` | Tabriz Assembly | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `True Brujah`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101927` | Tajdid | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Banu Haqim`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101933` | Talons of the Dead | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Gangrel antitribu`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101953` | Temple Hunting Ground | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Ministry`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101955` | Temptation of Greater Power | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101956` | Tend the Flock | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Baali`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101958` | Tension in the Ranks | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102343` | Terrifying Visage | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100023` | The Admonitions | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100052` | The Anarch Free Press | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100096` | The Art of Love | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Toreador antitribu`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100098` | The Art of Pain | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Toreador antitribu`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100135` | The Barrens | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100172` | The Black Throne | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Banu Haqim`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102236` | The British Museum, London | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100348` | The Church of Vindicated Faith | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100435` | The Coven | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100449` | The Crocodile Temple | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Ministry`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100490` | The Damned | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100543` | The Diamond Thunderbolt | Master | 1 | Scaffolded eligibility gating (`assignable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100656` | The Erciyes Fragments | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100667` | The Eternals of Sirius | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `4`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100945` | The Hungry Coyote | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100946` | The Hunt Club | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101042` | The Khabar: Community | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Banu Haqim`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101070` | The Labyrinth | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Nosferatu`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101110` | The Line | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101127` | The Louvre, Paris | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Toreador`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101157` | The Malkavian Seven Miseries | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Malkavian`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101172` | The Marrakesh Codex | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101187` | The Mausoleum, Venice | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Giovanni`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102240` | The Mithraeum, London | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101355` | The Parthenon | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101358` | The Path of Blood | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Banu Haqim`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101359` | The Path of Bone | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Giovanni`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101362` | The Path of Harmony | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Ahrimane`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101363` | The Path of Lilith | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101364` | The Path of Metamorphosis | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Tzimisce`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101365` | The Path of Night | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Lasombra`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101366` | The Path of Paradox | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Ravnos`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101367` | The Path of Retribution | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Salubri antitribu`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101368` | The Path of Service | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Gargoyle`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101369` | The Path of Tears | Master | 1 | Scaffolded eligibility gating (clan: `Salubri`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101373` | The Path of Typhon | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Ministry`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101370` | The Path of the Feral Heart | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Gangrel antitribu`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101536` | The Rack | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101562` | The Realm of the Black Sun | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Ministry`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101653` | The Rose Foundation | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101662` | The Rumor Mill, Tabloid Newspaper | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101708` | The Secret Library of Alexandria | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Nosferatu`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102244` | The Shard, London | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101800` | The Slaughterhouse | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Harbinger of Skulls`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101839` | The Spawning Pool | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Nosferatu`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101881` | The Stranger Among Us | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102017` | The Treatment | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Ravnos`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101968` | Therbold Realty | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101969` | Thicker than Blood | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Blood Brother`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101980` | Threestar Cab Company | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101987` | Tomb of Rameses III | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101989` | Toreador Grand Ball | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Toreador`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102001` | Tower of London | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Giovanni`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102002` | Toy Chest Test | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102005` | Traditionalist | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102006` | Tragic Love Affair | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102009` | Transcendent Laibon | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102018` | Treaty of Laibach | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Ministry / Tremere`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102020` | Tremere Convocation | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Tremere`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102027` | Trophy: Chosen | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102028` | Trophy: Clan Respect | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102029` | Trophy: Diablerie | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102030` | Trophy: Discipline | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102031` | Trophy: Domain | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102032` | Trophy: Hunting Ground | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102033` | Trophy: Library | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102034` | Trophy: No Questions | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102035` | Trophy: Progeny | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102036` | Trophy: Retainers | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102037` | Trophy: Revered | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102038` | Trophy: Safe Passage | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102039` | Trophy: Wealth | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102040` | True Faith | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102049` | Twilight Camp | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102050` | Twisted Forest | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Gangrel antitribu`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102052` | Two Wrongs | Master | 1 | Scaffolded eligibility gating (`assignable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102055` | Unacceptable Appearance | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102066` | Underworld Hunting Ground | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Banu Haqim`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102345` | Unholy Sacrament | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102074` | Unity | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Visionary`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102075` | University Hunting Ground | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Tremere antitribu`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102080` | Unnatural Disaster | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102084` | Uptown Hunting Ground | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Ventrue`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102086` | Using the Advantage | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Nosferatu antitribu`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102088` | Vampiric Disease | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102092` | Vast Wealth | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102108` | Ventrue Directorate Assembly | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Ventrue`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102109` | Ventrue Headquarters | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Ventrue`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102110` | Ventrue Investment | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Ventrue antitribu`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102113` | Vessel | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102117` | Vicissitude Poisoning | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102119` | Vigil: The Thin Line | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Defender`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102121` | Villein | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102123` | Virolax Facility | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102126` | Visit from the Capuchin | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102132` | Vox Domini | Master | 1 | Scaffolded eligibility gating (poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102133` | Vox Senis | Master | 1 | Scaffolded eligibility gating (`assignable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102134` | Vulnerability | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102189` | WMRH Talk Radio | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102142` | Wall Street Night, Financial Newspaper | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102147` | Warning Sirens | Master | 1 | Scaffolded eligibility gating (`assignable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102149` | Warsaw Station | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Nosferatu`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102150` | Warzone Hunting Ground | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Brujah`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102151` | Wash | Master | 1 | Scaffolded eligibility gating (`assignable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102152` | Wasserschloss Anif, Austria | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Tremere`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102153` | Waste Management Operation | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Brujah antitribu`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102155` | Watchtower: Chosen are Called | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102156` | Watchtower: Four Ride Forth | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102158` | Watchtower: The Wolves Feed | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102166` | Week of Nightmares | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Ravnos`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102167` | Weeping Stone | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102176` | Whispers of the Nictuku | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102180` | Wider View | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102198` | XTC-Laced Blood | Master | 1 | Scaffolded eligibility gating (`assignable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102199` | Yawp Court | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102201` | Yoruba Shrine | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Banu Haqim`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102211` | Zoning Board | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102212` | Zoo Hunting Ground | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Gangrel`, poolCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102368` | Academia de Campe\u00f5es, S\u00e3o Paulo | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Brujah`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102371` | Bar \u00daltimo Trago, Campina Grande | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102374` | Circulatory System Outlet | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102375` | Convento da Penha, Vila Velha | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102377` | Destilaria Estrela da Para\u00edba | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Nosferatu`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102378` | Double Spiral Corporation | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102387` | Palavra Sagrada, Rio de Janeiro | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Caitiff`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102366` | Porto de Santos | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102388` | Respected Representative | Master | 1 | Scaffolded eligibility gating (type: `master`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102390` | St. Patrick's Cathedral, New York | Master | 1 | Scaffolded eligibility gating (type: `master`, clan: `Lasombra`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102369` | The Art Hole, New York | Master | 1 | Scaffolded eligibility gating (type: `master`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |

</details>


<details>
<summary>Political Actions — 173 unfinished cards (source: StandardCardsPoliticalActions.java)</summary>

Source: [StandardCardsPoliticalActions.java](../vtes-engine/src/main/java/net/vekn/vtes/cards/StandardCardsPoliticalActions.java)

| ID | Card | Type | Actions | Current Behavior | Status |
|---|---|---|---:|---|---|
| `100038` | Alastor | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100056` | Anarch Salon | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100059` | Anarchist Uprising | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100060` | Anathema | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100064` | Ancient Influence | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100084` | Archon | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100115` | Autarkis Persecution | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100116` | Auto-da-f\u00e9 | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102268` | Banu Haqim Justicar | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100151` | Benefit Performance | Political Action | 1 | Scaffolded eligibility gating (type: `political`, clan: `Daughter of Cacophony`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100158` | Beyond Reproach | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100210` | Blood Siege | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100255` | Brinksmanship | Political Action | 1 | Scaffolded eligibility gating (type: `political`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100262` | Brujah Justicar | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100284` | Camarilla Exemplary | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100285` | Camarilla Threat | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102270` | Camarilla's Iron Fist | Political Action | 1 | Scaffolded eligibility gating (type: `political`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100289` | Can't Take it with You | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100294` | Cardinal Benediction | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100371` | Code of Milan Suspended | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102312` | Cold War | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100382` | Command of the Harpies | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102271` | Confiscation | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100410` | Consanguineous Boon | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100411` | Consanguineous Condemnation | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100431` | Corruption's Purge | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100451` | Crusade: Amsterdam | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100452` | Crusade: Aragon | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100453` | Crusade: Atlanta | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100454` | Crusade: Barcelona | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100455` | Crusade: Berlin | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100456` | Crusade: Brussels | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100457` | Crusade: Chicago | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100458` | Crusade: Detroit | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100459` | Crusade: Dublin | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100460` | Crusade: Frankfurt | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100461` | Crusade: Geneva | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100462` | Crusade: Houston | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100463` | Crusade: Istanbul | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100464` | Crusade: London | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100465` | Crusade: Mexico City | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100466` | Crusade: Miami | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100467` | Crusade: New York | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100468` | Crusade: Paris | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100469` | Crusade: Philadelphia | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100470` | Crusade: Pittsburgh | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100471` | Crusade: Rome | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100472` | Crusade: Toronto | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100473` | Crusade: Washington, D.C. | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100481` | Cunctator Motion | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100525` | Deploy the Hand | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100557` | Disputed Territory | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100564` | Diversity | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100569` | Dogs of War | Political Action | 1 | Scaffolded eligibility gating (type: `political`, clan: `Brujah antitribu`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100570` | Domain Challenge | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100583` | Dramatic Upheaval | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100605` | Eat the Rich | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102318` | Empires Fall | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100671` | Exclusion Principle | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100672` | Excommunication | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102276` | Expulsion | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100700` | Fanfare for Elysium | Political Action | 2 | Scaffolded eligibility gating (type: `political`, disciplines: `mel`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100732` | Finding the Path | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100736` | Firebrand | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100737` | First Tradition: The Masquerade | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100790` | Free States Rant | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100806` | Gangrel Justicar | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100829` | Giovanni Acceptance | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100881` | Hand Intervention | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100922` | Hiding in the Open | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100923` | Hierophant | Political Action | 1 | Scaffolded eligibility gating (type: `political`, clan: `Ministry`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100928` | High Stakes | Political Action | 1 | Scaffolded eligibility gating (type: `political`, clan: `Ventrue`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100933` | Honor the Elders | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100960` | Imperator | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101003` | Investiture | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101004` | Invitation Accepted | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101022` | Jericho Founding | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101031` | Justicar Retribution | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101052` | Kindred Restructure | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101053` | Kindred Segregation | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101069` | Kuta | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102272` | Lasombra Justicar | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101087` | Legacy of Pander | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101099` | Lextalionis | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101109` | Lily Prelude | Political Action | 2 | Scaffolded eligibility gating (type: `political`, disciplines: `mel`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101154` | Malkavian Justicar | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101167` | Mark of the Damned | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101184` | Masquerade Enforcement | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101208` | Might of the Camarilla | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101260` | My Kin Against the World | Political Action | 1 | Scaffolded eligibility gating (type: `political`, bloodCost: `X`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101266` | National Guard Support | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101271` | Neonate Breach | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101299` | Nosferatu Justicar | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101339` | Overseer | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101377` | Patsy | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101380` | Peace Treaty | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101390` | Permanent Vacation | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101391` | Perpetual Care | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101393` | Persona Non Grata | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101414` | Political Flux | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101417` | Political Stranglehold | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101447` | Praxis Seizure: Amsterdam | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101448` | Praxis Seizure: Athens | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101449` | Praxis Seizure: Atlanta | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101450` | Praxis Seizure: Barcelona | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101451` | Praxis Seizure: Berlin | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101452` | Praxis Seizure: Boston | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101453` | Praxis Seizure: Brussels | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101454` | Praxis Seizure: Cairo | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101455` | Praxis Seizure: Chicago | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101456` | Praxis Seizure: Cleveland | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101457` | Praxis Seizure: Dallas | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101458` | Praxis Seizure: Dublin | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101459` | Praxis Seizure: Frankfurt | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101460` | Praxis Seizure: Geneva | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101461` | Praxis Seizure: Glasgow | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101462` | Praxis Seizure: Houston | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101463` | Praxis Seizure: Istanbul | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101464` | Praxis Seizure: London | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101465` | Praxis Seizure: Miami | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101466` | Praxis Seizure: Monaco | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101467` | Praxis Seizure: Paris | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101468` | Praxis Seizure: Rome | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101469` | Praxis Seizure: Seattle | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101470` | Praxis Seizure: Stockholm | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101471` | Praxis Seizure: Venice | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101472` | Praxis Seizure: Washington, D.C. | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102307` | Praxis Seizure: York | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101473` | Praxis Solomon | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101499` | Protect Thine Own | Political Action | 1 | Scaffolded eligibility gating (type: `political`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101514` | Public Vilification | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101535` | Rabble Razing | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102303` | Raising the Portcullis | Political Action | 1 | Scaffolded eligibility gating (type: `political`, clan: `Lasombra`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101551` | Ravnos Acceptance | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101567` | Reckless Agitation | Political Action | 1 | Scaffolded eligibility gating (type: `political`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101583` | Regaining the Upper Hand | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101590` | Reinforcements | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101591` | Reins of Power | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101629` | Reversal of Fortunes | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101630` | Revocation of Tyre | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101631` | Revolutionary Council | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101663` | Rumors of Gehenna | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101666` | Sabbat Inquisitor | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101667` | Sabbat Priest | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101668` | Sabbat Threat | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101671` | Sacrifice | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101695` | Scourge | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101699` | Screw the Masquerade! | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101723` | Seraph | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101815` | Snipe Hunt | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101915` | Sweeper | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101952` | Templar | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100623` | The Eldest Command Undeath | Political Action | 1 | Scaffolded eligibility gating (type: `political`, bloodCost: `X`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100731` | The Final Nights | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101192` | The Meddling of Semsith | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101379` | The Peace of Khetamon | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101709` | The Secret Must Be Kept | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101986` | Tithings | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101990` | Toreador Justicar | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102004` | Tradition Upheld | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102010` | Transfer of Power | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102019` | Treaty of Tyre Enforced | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102021` | Tremere Justicar | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102022` | Tribunal Judgment | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102042` | Trumped-Up Charges | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102099` | Veles' Hunt | Political Action | 1 | Scaffolded eligibility gating (type: `political`, clan: `Gangrel`, poolCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102111` | Ventrue Justicar | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102348` | War of Ages | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102148` | Warrant | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102157` | Watchtower: Greatest Fall | Political Action | 1 | Scaffolded eligibility gating (type: `political`, poolCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102195` | Wrath of the Inner Circle | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102200` | Year of Fortune | Political Action | 1 | Scaffolded eligibility gating (type: `political`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102383` | Information Exchange | Political Action | 1 | Scaffolded eligibility gating (type: `political`, clan: `Nosferatu`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |

</details>


<details>
<summary>Reactions — 148 unfinished cards (source: StandardCardsReactions.java)</summary>

Source: [StandardCardsReactions.java](../vtes-engine/src/main/java/net/vekn/vtes/cards/StandardCardsReactions.java)

| ID | Card | Type | Actions | Current Behavior | Status |
|---|---|---|---:|---|---|
| `100005` | Abandoning the Flesh | Combat / Reaction | 2 | Scaffolded eligibility gating (type: `reaction`, disciplines: `dem`, `assignable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100092` | Army of Apparitions | Reaction | 2 | Scaffolded eligibility gating (type: `reaction`, disciplines: `chi`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100118` | Aversion | Reaction | 3 | Scaffolded eligibility gating (type: `reaction`, disciplines: `val cel`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100122` | Babble | Reaction | 2 | Scaffolded eligibility gating (type: `reaction`, disciplines: `dem`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102218` | Bait and Switch | Reaction | 1 | Scaffolded eligibility gating (type: `reaction`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100161` | Bind the Night-Walker | Reaction | 1 | Scaffolded eligibility gating (type: `reaction`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100171` | Black Sunrise | Reaction | 2 | Scaffolded eligibility gating (type: `reaction`, disciplines: `qui`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100189` | Bliss | Combat / Reaction | 3 | Scaffolded eligibility gating (type: `reaction`, disciplines: `dom pre`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100224` | Bloodstorm of Chorazin | Reaction | 1 | Scaffolded eligibility gating (type: `reaction`, clan: `Baali`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100272` | Burnt Offerings | Reaction | 2 | Scaffolded eligibility gating (type: `reaction`, disciplines: `aus`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100283` | Camaraderie | Reaction | 2 | Scaffolded eligibility gating (type: `reaction`, disciplines: `san`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100293` | Car Bomb | Reaction | 1 | Scaffolded eligibility gating (type: `reaction`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100295` | Cardinal Sin: Failure of Mission | Reaction | 1 | Scaffolded eligibility gating (type: `reaction`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100296` | Cardinal Sin: Insubordination | Reaction | 1 | Scaffolded eligibility gating (type: `reaction`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100308` | Cats' Guidance | Reaction | 2 | Scaffolded eligibility gating (type: `reaction`, disciplines: `ani`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100404` | Conflict of Interests | Reaction | 1 | Scaffolded eligibility gating (type: `reaction`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100406` | Confusion of the Eye | Reaction | 2 | Scaffolded eligibility gating (type: `reaction`, disciplines: `obf`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100417` | Consume the Dead | Action / Reaction | 2 | Scaffolded eligibility gating (type: `action/reaction`, clan: `Nagaraja`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100432` | Coterie Tactics | Reaction | 1 | Scaffolded eligibility gating (type: `reaction`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100437` | Covincraft | Reaction | 1 | Scaffolded eligibility gating (type: `reaction`, clan: `Kiasyd`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100447` | Crimson Fury | Combat / Reaction | 4 | Scaffolded eligibility gating (type: `reaction`, disciplines: `ani`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100498` | Darksight | Reaction | 2 | Scaffolded eligibility gating (type: `reaction`, disciplines: `obt`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102219` | Deep Ecology | Reaction | 3 | Scaffolded eligibility gating (type: `reaction`, disciplines: `ani for pro`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100523` | Denial of Aphrodite's Favor | Combat / Reaction | 4 | Scaffolded eligibility gating (type: `reaction`, disciplines: `dom for`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100532` | Detect Authority | Reaction | 3 | Scaffolded eligibility gating (type: `reaction`, disciplines: `ani ser tha`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100534` | Determine | Reaction | 1 | Scaffolded eligibility gating (type: `reaction`, disciplines: `viz`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100542` | Diabolic Lure | Reaction | 3 | Scaffolded eligibility gating (type: `reaction`, disciplines: `dai aus`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102353` | Dogged Pursuit | Reaction | 2 | Scaffolded eligibility gating (type: `reaction`, disciplines: `ani`, clan: `Ravnos`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100578` | Draba | Action / Reaction | 2 | Scaffolded eligibility gating (type: `action/reaction`, disciplines: `chi`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100586` | Dread Gaze | Reaction | 2 | Scaffolded eligibility gating (type: `reaction`, disciplines: `pre`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100599` | Ears of the Hare | Reaction | 3 | Scaffolded eligibility gating (type: `reaction`, disciplines: `spi pro`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100610` | Ecstasy | Reaction | 2 | Scaffolded eligibility gating (type: `reaction`, disciplines: `ser`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100618` | Elder Intervention | Reaction | 1 | Scaffolded eligibility gating (type: `reaction`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100619` | Elder Kindred Network | Reaction | 1 | Scaffolded eligibility gating (type: `reaction`, clan: `Ventrue`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100621` | Elder Michaelis's Hold | Reaction | 1 | Scaffolded eligibility gating (type: `reaction`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100628` | Eluding the Arms of Morpheus | Reaction | 1 | Scaffolded eligibility gating (type: `reaction`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100648` | Ensconced | Action / Reaction | 2 | Scaffolded eligibility gating (type: `action/reaction`, disciplines: `vis`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102319` | Ensnare a Beast | Reaction | 2 | Scaffolded eligibility gating (type: `reaction`, disciplines: `ani cel`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100668` | Evil Eye | Combat / Reaction | 2 | Scaffolded eligibility gating (type: `reaction`, disciplines: `mal`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100675` | Extortion | Reaction | 2 | Scaffolded eligibility gating (type: `reaction`, disciplines: `ser`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100680` | Eyes of Argus | Reaction | 2 | Scaffolded eligibility gating (type: `reaction`, disciplines: `aus`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100683` | Eyes of the Beast | Reaction | 2 | Scaffolded eligibility gating (type: `reaction`, disciplines: `pro`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100684` | Eyes of the Dead | Reaction | 2 | Scaffolded eligibility gating (type: `reaction`, disciplines: `nec`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100685` | Eyes of the Night | Reaction | 2 | Scaffolded eligibility gating (type: `reaction`, disciplines: `obt`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102222` | Eyes of the Wild | Reaction | 1 | Scaffolded eligibility gating (type: `reaction`, clan: `Gangrel`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100690` | Faerie Wards | Reaction | 3 | Scaffolded eligibility gating (type: `reaction`, disciplines: `myt aus`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100699` | Familial Bond | Reaction | 1 | Scaffolded eligibility gating (type: `reaction`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100705` | Fast Reaction | Reaction | 2 | Scaffolded eligibility gating (type: `reaction`, disciplines: `aus`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100706` | Fata Amria | Combat / Reaction | 2 | Scaffolded eligibility gating (type: `reaction`, disciplines: `chi`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100729` | Fillip | Reaction | 1 | Scaffolded eligibility gating (type: `reaction`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100730` | Final Loosening | Reaction | 3 | Scaffolded eligibility gating (type: `reaction`, disciplines: `aus dem for`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100755` | Folderol | Reaction | 3 | Scaffolded eligibility gating (type: `reaction`, disciplines: `myt aus`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100757` | Follow the Blood | Reaction | 1 | Scaffolded eligibility gating (type: `reaction`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100762` | Forced Vigilance | Reaction | 2 | Scaffolded eligibility gating (type: `reaction`, disciplines: `for`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100778` | Foul Blood | Reaction | 2 | Scaffolded eligibility gating (type: `reaction`, disciplines: `qui`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100792` | Friend of Mine | Reaction | 3 | Scaffolded eligibility gating (type: `reaction`, disciplines: `for nec obt`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100797` | Funeral Wake | Reaction | 2 | Scaffolded eligibility gating (type: `reaction`, disciplines: `nec`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100815` | Gestalt | Reaction | 2 | Scaffolded eligibility gating (type: `reaction`, disciplines: `san`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100835` | Glare of Lies | Reaction | 2 | Scaffolded eligibility gating (type: `reaction`, disciplines: `aus obe`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100863` | Guard Dogs | Reaction | 2 | Scaffolded eligibility gating (type: `reaction`, disciplines: `ani`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100868` | Guardian Vigil | Reaction | 7 | Scaffolded eligibility gating (type: `reaction`, disciplines: `aus cel for`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100887` | Hard Case | Reaction | 2 | Scaffolded eligibility gating (type: `reaction`, disciplines: `for`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100920` | Hide the Heart | Reaction | 3 | Scaffolded eligibility gating (type: `reaction`, disciplines: `val aus`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100948` | Ignis Fatuus | Reaction | 2 | Scaffolded eligibility gating (type: `reaction`, disciplines: `chi`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100957` | Immaculate Vitae | Reaction | 2 | Scaffolded eligibility gating (type: `reaction`, disciplines: `qui`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100995` | Instinctive Reaction | Reaction | 2 | Scaffolded eligibility gating (type: `reaction`, disciplines: `ani`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100998` | Internal Recursion | Reaction | 3 | Scaffolded eligibility gating (type: `reaction`, disciplines: `tem pre`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101009` | Iron Heart | Reaction | 2 | Scaffolded eligibility gating (type: `reaction`, disciplines: `pot pre`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101010` | Irregular Protocol | Reaction | 1 | Scaffolded eligibility gating (type: `reaction`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101038` | Keep it Simple | Reaction | 1 | Scaffolded eligibility gating (type: `reaction`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101049` | Kindred Coercion | Reaction | 2 | Scaffolded eligibility gating (type: `reaction`, disciplines: `dom`, bloodCost: `X`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101058` | King's Favor | Reaction | 1 | Scaffolded eligibility gating (type: `reaction`, clan: `Guruhi`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101088` | Legacy of Power | Reaction | 1 | Scaffolded eligibility gating (type: `reaction`, bloodCost: `3`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101093` | Legwork | Reaction | 1 | Scaffolded eligibility gating (type: `reaction`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101126` | Lost in Translation | Reaction | 1 | Scaffolded eligibility gating (type: `reaction`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101130` | Loyalist | Reaction | 1 | Scaffolded eligibility gating (type: `reaction`, clan: `Ventrue antitribu`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101156` | Malkavian Rider Clause | Reaction | 1 | Scaffolded eligibility gating (type: `reaction`, clan: `Malkavian`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101195` | Melange | Reaction | 2 | Scaffolded eligibility gating (type: `reaction`, disciplines: `aus`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101201` | Mental Maze | Reaction | 2 | Scaffolded eligibility gating (type: `reaction`, disciplines: `obf`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101218` | Ministry | Reaction | 1 | Scaffolded eligibility gating (type: `reaction`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101221` | Minor Irritation | Reaction | 1 | Scaffolded eligibility gating (type: `reaction`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101227` | Mistaken Identity | Reaction | 1 | Scaffolded eligibility gating (type: `reaction`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101274` | Nest of Eagles | Reaction | 1 | Scaffolded eligibility gating (type: `reaction`, clan: `Banu Haqim`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101275` | Netwar | Reaction | 3 | Scaffolded eligibility gating (type: `reaction`, disciplines: `aus chi dem`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102254` | Night Terrors | Reaction | 2 | Scaffolded eligibility gating (type: `reaction`, disciplines: `obf pre`, clan: `Ravnos`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101309` | Obedience | Reaction | 2 | Scaffolded eligibility gating (type: `reaction`, disciplines: `dom`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102256` | One With the Land | Reaction | 2 | Scaffolded eligibility gating (type: `reaction`, disciplines: `pro`, clan: `Tzimisce`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101322` | Open Dossier | Reaction | 1 | Scaffolded eligibility gating (type: `reaction`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101325` | Ophidian Gaze | Reaction | 2 | Scaffolded eligibility gating (type: `reaction`, disciplines: `pre ser`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101343` | Pack Tactics | Reaction | 1 | Scaffolded eligibility gating (type: `reaction`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102231` | Party Out Of Bounds | Reaction | 3 | Scaffolded eligibility gating (type: `reaction`, disciplines: `obf pre pro`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101381` | Peacemaker | Reaction | 3 | Scaffolded eligibility gating (type: `reaction`, disciplines: `obe pre`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101406` | Poison Pill | Reaction | 1 | Scaffolded eligibility gating (type: `reaction`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101413` | Political Backlash | Reaction | 1 | Scaffolded eligibility gating (type: `reaction`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101428` | Power of All | Reaction | 1 | Scaffolded eligibility gating (type: `reaction`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101475` | Precognition | Reaction | 2 | Scaffolded eligibility gating (type: `reaction`, disciplines: `aus`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101477` | Predator's Communion | Reaction | 3 | Scaffolded eligibility gating (type: `reaction`, disciplines: `abo`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102214` | Protected District | Reaction | 1 | Scaffolded eligibility gating (type: `reaction`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101506` | Pseudo-Blindness | Reaction | 2 | Scaffolded eligibility gating (type: `reaction`, disciplines: `chi`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101516` | Pulling Strings | Reaction | 2 | Scaffolded eligibility gating (type: `reaction`, disciplines: `dom`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101521` | Purification | Action / Reaction | 2 | Scaffolded eligibility gating (type: `action/reaction`, disciplines: `qui`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101531` | Quicken Sight | Reaction | 2 | Scaffolded eligibility gating (type: `reaction`, disciplines: `aus cel`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101547` | Rat's Warning | Reaction | 2 | Scaffolded eligibility gating (type: `reaction`, disciplines: `ani`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101559` | Read the Winds | Reaction | 2 | Scaffolded eligibility gating (type: `reaction`, disciplines: `ani aus`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101581` | Reform Body | Combat / Reaction | 4 | Scaffolded eligibility gating (type: `reaction`, disciplines: `vic`, `assignable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101623` | Revelation of Despair | Reaction | 2 | Scaffolded eligibility gating (type: `reaction`, disciplines: `ser`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101633` | Rewind Time | Reaction | 3 | Scaffolded eligibility gating (type: `reaction`, disciplines: `tem pre`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101674` | Salt of Thoth | Reaction | 1 | Scaffolded eligibility gating (type: `reaction`, clan: `Tremere`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101683` | Savannah Runner | Reaction | 2 | Scaffolded eligibility gating (type: `reaction`, disciplines: `cel`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101691` | Scobax | Reaction | 3 | Scaffolded eligibility gating (type: `reaction`, disciplines: `str pre`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101701` | Scry the Hearthstone | Reaction | 3 | Scaffolded eligibility gating (type: `reaction`, disciplines: `vis tha`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101717` | Sense the Savage Way | Reaction | 2 | Scaffolded eligibility gating (type: `reaction`, disciplines: `ani`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102339` | Sentry Signal | Reaction | 2 | Scaffolded eligibility gating (type: `reaction`, disciplines: `ani tha`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101730` | Set's Call | Reaction | 2 | Scaffolded eligibility gating (type: `reaction`, disciplines: `ser`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102294` | Shadow Sentinel | Reaction | 2 | Scaffolded eligibility gating (type: `reaction`, disciplines: `obl`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101754` | Shape Mastery | Combat / Reaction | 2 | Scaffolded eligibility gating (type: `reaction`, disciplines: `pro`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101758` | Shattered Mirror | Reaction | 2 | Scaffolded eligibility gating (type: `reaction`, disciplines: `dem`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101766` | Shilmulo Deception | Reaction | 2 | Scaffolded eligibility gating (type: `reaction`, disciplines: `chi`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101783` | Sins of the Cauchemar | Reaction | 2 | Scaffolded eligibility gating (type: `reaction`, disciplines: `aus`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101824` | Sonar | Reaction | 2 | Scaffolded eligibility gating (type: `reaction`, disciplines: `pro`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101837` | Sound of a Breaking Oath | Action / Reaction | 2 | Scaffolded eligibility gating (type: `action/reaction`, disciplines: `aus dom`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101840` | Speak with Spirits | Reaction | 3 | Scaffolded eligibility gating (type: `reaction`, disciplines: `spi ani`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101887` | Strix | Reaction | 2 | Scaffolded eligibility gating (type: `reaction`, disciplines: `str`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101899` | Summon Spirit Beast | Combat / Reaction | 5 | Scaffolded eligibility gating (type: `reaction`, disciplines: `spi ani`, bloodCost: `X`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101906` | Supernatural Resistance | Combat / Reaction | 2 | Scaffolded eligibility gating (type: `reaction`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101909` | Surprise Influence | Reaction | 1 | Scaffolded eligibility gating (type: `reaction`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101926` | Tainted Vitae | Reaction | 1 | Scaffolded eligibility gating (type: `reaction`, clan: `Ministry`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101929` | Taking the Skin: Vulture | Reaction | 3 | Scaffolded eligibility gating (type: `reaction`, disciplines: `abo`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101959` | Terra Incognita | Reaction | 1 | Scaffolded eligibility gating (type: `reaction`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `100505` | The Deadliest Sin | Reaction | 1 | Scaffolded eligibility gating (type: `reaction`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101233` | The Mole | Reaction | 3 | Scaffolded eligibility gating (type: `reaction`, disciplines: `ani cel dom`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101307` | The Oath | Combat / Reaction | 2 | Scaffolded eligibility gating (type: `reaction`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101967` | Their Master's Voice | Reaction | 1 | Scaffolded eligibility gating (type: `reaction`, clan: `Tremere / Tremere antitribu`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `101999` | Touch of Pain | Reaction | 2 | Scaffolded eligibility gating (type: `reaction`, disciplines: `pot`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102014` | Treachery | Reaction | 2 | Scaffolded eligibility gating (type: `reaction`, disciplines: `pre`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102016` | Treat the Sick Mind | Action / Reaction | 3 | Scaffolded eligibility gating (type: `action/reaction`, disciplines: `obe dem`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102284` | Truth in Darkness | Reaction | 2 | Scaffolded eligibility gating (type: `reaction`, disciplines: `obl`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102069` | Undying Thirst | Reaction | 1 | Scaffolded eligibility gating (type: `reaction`, clan: `Baali`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102081` | Unseen Hibernation | Reaction | 3 | Scaffolded eligibility gating (type: `reaction`, disciplines: `abo`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102096` | Veil of Silence | Reaction | 2 | Scaffolded eligibility gating (type: `reaction`, disciplines: `qui`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102098` | Veiled Sight | Reaction | 2 | Scaffolded eligibility gating (type: `reaction`, disciplines: `chi`, bloodCost: `2`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102101` | Vendetta | Reaction | 1 | Scaffolded eligibility gating (type: `reaction`, clan: `Brujah antitribu`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102265` | Visions of Zapathasura | Reaction | 2 | Scaffolded eligibility gating (type: `reaction`, disciplines: `obf pre`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102129` | Voice of Madness | Reaction | 2 | Scaffolded eligibility gating (type: `reaction`, disciplines: `dem`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102130` | Voices of the Castle | Reaction | 3 | Scaffolded eligibility gating (type: `reaction`, disciplines: `vis tha`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102186` | Winged Second | Reaction | 1 | Scaffolded eligibility gating (type: `reaction`, disciplines: `fli`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102197` | Wrong and Crosswise | Reaction | 2 | Scaffolded eligibility gating (type: `reaction`, disciplines: `dem`, bloodCost: `1`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |
| `102379` | Emboldened Councilor | Reaction | 2 | Scaffolded eligibility gating (type: `reaction`, `assignable`, `usable`); no effect/resolution logic yet. | Unfinished (Stub) |

</details>


## 4. Cards With No Associated Game Action (`1,822` crypt cards)

All 1,822 cards without `.gameAction(...)` are crypt cards (1,802 Vampires across Groups 1–7 and 20 Imbued). 237 declare innate `.bleed(...)` / `.strength(...)` stats, and `200106` Anneke (G1) also declares `.allowsCrossTableBlock(...)`.


<details>
<summary>Imbued — 20 cards (source: StandardCardsImbued.java)</summary>

Source: [StandardCardsImbued.java](../vtes-engine/src/main/java/net/vekn/vtes/cards/StandardCardsImbued.java)

| ID | Card | Type | Notes | Status |
|---|---|---|---|---|
| `200102` | Anna "Dictatrix11" Suljic (G4) | Imbued | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200181` | B\u00e9atrice "Oracle171" Tremblay (G4) | Imbued | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200397` | Earl "Shaka74" Deams (G4) | Imbued | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200432` | Erick "Shophet125" Franco (G4) | Imbued | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200479` | Fran\u00e7ois "Warden" Loehr (G4) | Imbued | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200632` | Inez "Nurse216" Villagrande (G4) | Imbued | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200656` | Jack "Hannibal137" Harmon (G4) | Imbued | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200689` | Jennie "Cassie247" Orne (G4) | Imbued | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200690` | Jennifer "Flame61" Vidisania (G4) | Imbued | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200715` | John "Cop90" O'Malley (G4) | Imbued | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200825` | Leaf "Potter116" Pankowski (G4) | Imbued | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200846` | Liz "Ticket312" Thornton (G4) | Imbued | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200886` | Lupe "Cabbie22" Droin (G4) | Imbued | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200907` | Maman Boumba (G4) | Imbued | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200934` | Marion "Teacher193" Perks (G4) | Imbued | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201103` | Paul "Sixofswords29" Moreton (G4) | Imbued | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201108` | Pedro Cortez (G4) | Imbued | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201115` | Peter "Outback295" Rophail (G4) | Imbued | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201386` | Travis "Traveler72" Miller (G4) | Imbued | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201481` | Xian "DziDzat155" Quan (G4) | Imbued | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |

</details>


<details>
<summary>Vampires Group 1 — 119 cards (source: StandardCardsVampiresGroup1.java)</summary>

Source: [StandardCardsVampiresGroup1.java](../vtes-engine/src/main/java/net/vekn/vtes/cards/StandardCardsVampiresGroup1.java)

| ID | Card | Type | Notes | Status |
|---|---|---|---|---|
| `200016` | Adrianne (G1) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `200022` | Agrippina (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200045` | Aleph (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200077` | Anastasia Grey (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200083` | Andreas, The Bard of Crete (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200088` | Angel (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200095` | Angus the Unruled (G1) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `200106` | Anneke (G1) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)`, `.allowsCrossTableBlock(...)` + innate minion actions. | No Game Action |
| `200107` | Anson (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200120` | Anvil (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200126` | Appolonius (G1 ADV) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200125` | Appolonius (G1) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `200148` | Astrid Thomas (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200159` | Badger (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200174` | Basilia (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200178` | Bear Paw (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200196` | Bianca (G1) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `200201` | Black Cat (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200217` | Brazil (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200240` | Camille Devereux, The Raven (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200243` | Cardano (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200253` | Cassandra, Magus Prime (G1) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `200271` | Chester DuBois (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200286` | Colin Flynn (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200298` | Courtland Leighton (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200304` | Crusher (G1) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `200312` | Dan Murdock (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200314` | Dancin' Dana (G1 ADV) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200313` | Dancin' Dana (G1) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `200330` | Delilah Easton (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200334` | Demetrius Slater (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200335` | Democritus (G1) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `200343` | Didi Meyers (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200345` | Dieter Kleist (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200346` | Dimple (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200354` | Dollface (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200362` | Don Cruez, The Idealist (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200368` | Dorian Strack (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200375` | Dr. Jest (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200376` | Dr. John Casey (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200387` | Dre, Leader of the Cold Dawn (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200392` | Duck (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200398` | Ebanezer Roush (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200411` | Eliott Sinclair, Virtuoso Thespian (G1) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `200419` | Emerson Bridges (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200461` | Felicia Mostrom (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200516` | Gideon Fontaine (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200517` | Gilbert Duane (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200523` | Gitane St. Claire (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200524` | Giuliano Vincenzi (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200539` | Grendel the Worm-Eaten (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200548` | Gunther, Beast Lord (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200577` | Hasina Kesi (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200579` | Heather Florent, The Opportunist (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200581` | Hector Sosa (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200588` | Helena Casimir (G1) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `200623` | Ignatius (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200625` | Igo the Hungry (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200684` | Jazz Wentworth (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200706` | Jing Wei (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200739` | Justine, Elder of Dallas (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200746` | Kallista, Master Sculptor (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200789` | KoKo (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200821` | Lazarus (G1 ADV) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200820` | Lazarus (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200869` | Luccia Paciola (G1) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `200870` | Lucian (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200876` | Lucretia, Cess Queen (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200887` | Lupo (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200892` | Lydia Van Cuelen (G1) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `200924` | Mariana Gilbert (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200929` | Mariel, Lady Thunder (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200945` | Marty Lechtansi (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200951` | Masika (G1 ADV) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200950` | Masika (G1) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `200973` | Melissa Barton (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200979` | Merrill Molitor (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200993` | Miranda Sanova (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201038` | Natasha Volfchek (G1) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `201039` | Navar McClaren (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201059` | Nik (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201065` | Normal (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201089` | Ozmo (G1) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `201145` | Quinton McDonnell (G1) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `201155` | Rake (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201156` | Ramiel DuPre (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201188` | Ricki Van Demsi (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201199` | Roland Bishop (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201200` | Roland Loussarian (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201201` | Roman Alexander (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201202` | Roreca Quaid (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201207` | Roxanne, Rectrix of the 13th Floor (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201210` | Rufina Soledad (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201217` | Sabine Lafitte (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201230` | Sammy (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201238` | Sarah Cobbler (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201256` | Sebastian Marley (G1) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `201262` | Selma the Repugnant (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201281` | Sheldon, Lord of the Clog (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201292` | Sir Walter Nash (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201301` | Smudge the Ignored (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201329` | Sylvester Simms (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201347` | Tatiana Romanov (G1) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `201368` | Thomas Thorne (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201371` | Tiberius, The Scandalmonger (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201372` | Timothy Crowley (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201394` | Tura Vaughn (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201396` | Tusk, The Talebearer (G1 ADV) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201395` | Tusk, The Talebearer (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201404` | Ulugh Beg, The Watcher (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201405` | Uma Hatch (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201415` | Uriah Winter (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201450` | Violette Prentiss (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201457` | Vliam Andor (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201476` | Wynn (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201493` | Yuri, The Talon (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201499` | Zack North (G1 ADV) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201498` | Zack North (G1) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `201503` | Zebulon (G1) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |

</details>


<details>
<summary>Vampires Group 2 — 403 cards (source: StandardCardsVampiresGroup2.java)</summary>

Source: [StandardCardsVampiresGroup2.java](../vtes-engine/src/main/java/net/vekn/vtes/cards/StandardCardsVampiresGroup2.java)

| ID | Card | Type | Notes | Status |
|---|---|---|---|---|
| `200001` | Aabbt Kindred (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200003` | Aaron Duggan, Cameron's Toady (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200004` | Abd al-Rashid (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200014` | Adonai (G2) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `200019` | Agaitas, The Scholar of Antiquities (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200020` | Agatha (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200029` | Aisha (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200031` | Aisling Sturbridge (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200033` | Akram (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200036` | Al-Ashrad, Amr of Alamut (G2 ADV) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200035` | Al-Ashrad, Amr of Alamut (G2) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `200049` | Alexandra (G2) | Vampire | No `.gameAction(...)`; declares innate `.bleed(3)` + innate minion actions. | No Game Action |
| `200063` | Alvaro, The Scion of Angelica (G2) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `200064` | Amadeo (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200069` | Ambrogino Giovanni (G2 ADV) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `200068` | Ambrogino Giovanni (G2) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `200070` | Ambrosio Luis Mon\u00e7ada, Plenipotentiary (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200071` | Amelia (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200074` | Amisa (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200079` | Anatole, Prophet of Gehenna (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200082` | Andrea Giovanni (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200084` | Andrei Puxon (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200090` | Angela Decker (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200091` | Angela Preston (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200092` | Angelica, The Canonicus (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200096` | Anisa Marianna Lopez (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200098` | Anka, Priestess of Thorns (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200100` | Ankla Hotep (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200112` | Antoinette DuChamp (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200113` | Anton (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200117` | Antonio Delgado (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200121` | Anwar (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200135` | Arika (G2) | Vampire | No `.gameAction(...)`; declares innate `.bleed(3)` + innate minion actions. | No Game Action |
| `200143` | Artemis (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201620` | Ashlesha (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200149` | Augustus Giovanni (G2) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `200150` | Aurora Van Brande, Paladin (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200152` | Ayelea, The Manipulator (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200155` | Aziz, Dammar of Istanbul (G2) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `200161` | Badr al-Budur (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200162` | Bajazet al-Nasir (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200170` | Barry (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200172` | Bartholomew (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200173` | Basil (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200179` | Beast, The Leatherface of Detroit (G2) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `200198` | Billy (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200199` | Bindusara, Historian of the Kindred (G2) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `200205` | Blaise (G2) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `200206` | Blanche Hill (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200210` | Blythe Candeleria (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200215` | Boy Toy (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200216` | Brachah (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200220` | Bronwen (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200221` | Brooke (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200225` | Bryan Van Duesen (G2) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `200180` | B\u00e9atrice L'Angou (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200232` | Cailean (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200233` | Caitlin (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200234` | Calebos (G2) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `200235` | Calebros, The Martyr (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200236` | Caliban (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200239` | Cameron (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200245` | Carlotta Giovanni (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200251` | Carter (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200260` | Celine Chevalier (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200265` | Chandler Hungerford (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200268` | Chas Giovanni Tello (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200272` | Christanius Lionel, The Mad Chronicler (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200273` | Christine Boscacci (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200275` | Cicatriz (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200281` | Claven (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200289` | Constanza Vinti (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200290` | Corine Marc\u00f3n (G2) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `200291` | Cornelius Ottavio (G2) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `200295` | Count Ormonde (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200301` | Cristofero Giovanni (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200306` | Cynthia Ingold (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200258` | C\u00e9leste, The Voice of a Secret (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200309` | Daliyah (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200310` | Damaskenos, Herald of Leandro (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200315` | Dani (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200318` | Danny Larkshill (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200320` | Darius Styx (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200323` | Darrell Boyce, Consul (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200328` | Dedefra (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200331` | Delilah Monroe (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200339` | Devin Bisley (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200352` | Dodd (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200355` | Dolphin Black (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200358` | Dominique (G2 ADV) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200357` | Dominique (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200367` | Donatien (G2) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `200369` | Doris McMillon (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200386` | Dragos (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200395` | Dylan (G2 ADV) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `200394` | Dylan (G2) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `200364` | D\u00f3nal O'Connor (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200405` | Egothha (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200412` | Elisabetta Romano (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200416` | Ellen Fence, the Tracker (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200426` | Enzo Giovanni, Pentex Board of Directors (G2 ADV) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200425` | Enzo Giovanni, Pentex Board of Directors (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200433` | Erinyi (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200438` | Ethan Locke (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200440` | Etrius (G2) | Vampire | No `.gameAction(...)`; declares innate `.bleed(3)` + innate minion actions. | No Game Action |
| `200446` | Evangeline (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200450` | Ezmerelda (G2) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `200457` | Faruq (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200459` | Fatima al-Faqadi (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200465` | Ferox, The Rock Lord (G2 ADV) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200464` | Ferox, The Rock Lord (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200466` | Fida'i (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200467` | Fidus, The Shrunken Beast (G2) | Vampire | No `.gameAction(...)`; declares innate `.strength(0)` + innate minion actions. | No Game Action |
| `200474` | Francesca Giovanni (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200476` | Francisco Domingo de Polonia (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200477` | Franciscus (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200478` | Fran\u00e7ois Villon (G2) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `200483` | Frederick the Weak (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200490` | Gabrin (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200495` | Gaspare Giovanni (G2) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `200491` | Ga\u00ebl Pilet (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200501` | Genevieve (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200506` | George Frederick (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200509` | Gerard (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200513` | Ghivran Dalaal, The Dead God (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200518` | Gillespi Giovanni (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200519` | Gillian Krader (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200520` | Giotto Verducci (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200522` | Gisela Harden, The Winnower (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200525` | Gloria Giovanni (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200529` | Goratrix (G2 ADV) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200528` | Goratrix (G2) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `200534` | Gratiano (G2) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `200538` | Greger Anderssen (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200540` | Greta Kircher (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200544` | Guido Lucciano (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200551` | Gustav Mallenhous (G2) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `200554` | Gwendolyn (G2) | Vampire | No `.gameAction(...)`; declares innate `.bleed(3)` + innate minion actions. | No Game Action |
| `200557` | Haakon Mortensen (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200558` | Hadrian Garrick (G2) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `200566` | Hannibal (G2 ADV) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200565` | Hannibal (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200567` | Hannigan (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200569` | Harika Guljan (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200573` | Harrod (G2) | Vampire | No `.gameAction(...)`; declares innate `.bleed(3)` + innate minion actions. | No Game Action |
| `200583` | Heinrick Schlempt (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200594` | Hesha Ruhadze (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200597` | High Priest Angra Mainyu (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200603` | Horatio (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200607` | Howler (G2) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `200609` | Huang, Blood Cultist (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200610` | Hugo (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200611` | Huitzilopochtli (G2) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `200614` | Husamettin (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200616` | Ian Forestal (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200617` | Ian Wallingford (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200620` | Idalia, Prophet of Guadalajara (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200622` | Ignacio, The Black Priest (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200626` | Iliana (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200628` | Ilse (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200631` | Imogen (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200634` | Ingrid Rossler (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200635` | Ingrid Russo (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200637` | Intisar (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200643` | Isabel Giovanni (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200642` | Isabel de Leon (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200647` | Itzahk Levine (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200649` | Ivan Krenyenko (G2 ADV) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `200648` | Ivan Krenyenko (G2) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `200652` | Jack (G2) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `200654` | Jack Dawson (G2 ADV) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200653` | Jack Dawson (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200659` | Jacko (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200662` | Jacob Bragg (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200666` | Jalal Sayad (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200670` | Jan Pieterzoon (G2 ADV) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200669` | Jan Pieterzoon (G2) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `200681` | Javier Montoya (G2 ADV) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200680` | Javier Montoya (G2) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `200697` | Jerry (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200700` | Jessica (G2 ADV) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200699` | Jessica (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200705` | Jimmy Dunn (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200709` | Joaquina Amaya (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200718` | Jorge De La Muerte, The Agent (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200719` | Josef (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200727` | Jost Werner (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200729` | Juan Cali (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200730` | Juanita Santiago (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200732` | Judah (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200734` | Julia Prima (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200735` | Julian Sanders (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200737` | Julius (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200745` | Kalinda (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200751` | Kanimana Belghazi (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200752` | Kanya Akhtar (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200755` | Karl (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200760` | Kassiym Malikhair (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200761` | Katarina (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200770` | Kemintiri (G2 ADV) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200769` | Kemintiri (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200771` | Kendrick (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200773` | Kephamos, High Priest of Marrakech (G2) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `200774` | Kervos, The Lieutenant (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200777` | Khalil Anvari (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200778` | Khalil Ravana (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200780` | Khay'tall, Snake of Eden (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200782` | Kij Dansky (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200786` | Kite (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200788` | Klaus van der Veken (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200791` | Korah (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200792` | Kostantin, Baro of the Caravan (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200793` | Krassimir (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200796` | Kurt Strauss (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200797` | Kyle Strathcona, Cardinal of Canada (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200802` | Lachlan, Noddist (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200809` | Lalitha (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200811` | Lambach (G2 ADV) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200810` | Lambach (G2) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `200814` | Larry (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200817` | Laurent de Valois (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200823` | Lazverinus, Thrall of Lambach (G2) | Vampire | No `.gameAction(...)`; declares innate `.strength(3)` + innate minion actions. | No Game Action |
| `200824` | Le Dinh Tho (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200826` | Leandro (G2) | Vampire | No `.gameAction(...)`; declares innate `.bleed(3)` + innate minion actions. | No Game Action |
| `200830` | Lena Rowe (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200832` | Leon (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200842` | Lisette Vizquel (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200843` | Lithrac (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200844` | Little Tailor of Prague (G2) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `200849` | Lolita (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200850` | Lolita Houston (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200875` | Lucita (G2 ADV) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200874` | Lucita (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200883` | Luma, Stone Beauty (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200889` | Luther (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200819` | L\u00e1z\u00e1r Dobrescu (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200898` | Magdelena Schaefer (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200899` | Makarios, The Seducer (G2) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `200910` | Marcellus (G2) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `200911` | March Halcyon (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200913` | Marciana Giovanni, Investigator (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200914` | Marconius (G2) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `200925` | Marianna (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200932` | Mario Giovanni (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200936` | Mark (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200940` | Marlene, The Infernalist (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200948` | Mary the Black (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200960` | Matteus, Flesh Sculptor (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200963` | Matthias (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200965` | Max Lowell (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200969` | Melek (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200972` | Melisande (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200978` | Mercy, Knight Inquisitor (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200980` | Meshenka (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200989` | Miller Delmardigan, Teacher of Bahari (G2) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `200994` | Mirembe Kabbada (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200995` | Miriam Benyona (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201000` | Mitchell, The Headhunter (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201004` | Monique (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201017` | Muaziz, Archon of Ulugh Beg (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201022` | Murat (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201024` | Muriel Foucade (G2) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `201025` | Muse (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201027` | Mustafa Rahman (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201034` | Nakova, Advocate of Golconda (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201037` | Natalia (G2) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `201520` | Nefertiti (G2 ADV) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201042` | Nefertiti (G2) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `201045` | Nehsi (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201047` | Nepata (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201051` | Nettie Hale (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201058` | Nigel the Shunned (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201060` | Nikolaus Vermeulen (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201067` | Nu, The Pillar (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201071` | Obsidian (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201073` | Ohanna (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201077` | Olivia (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201079` | Omaya (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201088` | Ox, Viceroy of the Hollows (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201090` | Panagos Levidis (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201094` | Pariah (G2) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `201095` | Parmenides (G2) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `201096` | Parnassus (G2) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `201098` | Patrizia Giovanni, Collector of Secrets (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201101` | Paul DiCarlo, The Alpha (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201114` | Peter Blaine (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201117` | Petru Sipos (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201121` | Philip van Vermeer IV (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201124` | Pieter (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201127` | Pochtli (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201136` | Pugfar (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201137` | Qadir ul-Ghani (G2) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `201139` | Queen Anne (G2) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `201140` | Quentin (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201143` | Qufur am-Heru (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201146` | Quira, The Bitch Queen (G2) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `201149` | Radeyah (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201152` | Rafaele Giovanni (G2) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `201153` | Raful al-Zarqa (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201157` | Ramiro (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201159` | Ramona (G2 ADV) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201158` | Ramona (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201162` | Ranjan Rishi, Camarilla Scholar (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201169` | Raziya Samater (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201171` | Rebekka, Chantry Elder of Munich (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201173` | Reg Driscoll (G2) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `201174` | Regilio, The Seeker of Akhenaten (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201175` | Regina Giovanni, The Right Hand of Augustus (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201178` | Remilliard, Devout Crusader (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201182` | Reverend Blackwood (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201184` | Rex, The Necronomist (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201186` | Richard Tauber, Ayelea's Puppet (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201187` | Richter, The Templar of Du Mont (G2) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `201190` | Rigby, Crusade Vanguard (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201208` | Royce (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201209` | Rudolfo Giovanni (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201219` | Sadie (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201224` | Salbatore Bokkengro (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201225` | Salinger (G2) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `201228` | Samantha (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201229` | Samat Ramal-Ra, Archon (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201231` | Samson (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201236` | Saqqaf, Keeper of the Grand Temple of Set (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201237` | Sarah Brando (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201240` | Sargon (G2) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `201241` | Sarisha Veliku (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201243` | Sarrasine (G2 ADV) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201242` | Sarrasine (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201245` | Sascha Vykos, The Angel of Caine (G2 ADV) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201244` | Sascha Vykos, The Angel of Caine (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201246` | Sasha Miklos (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201249` | Saxum, Master of Slaves (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201260` | Sela (G2 ADV) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201259` | Sela (G2) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `201264` | Sennuwy, The Promoter (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201275` | Shane Grimald (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201276` | Shannon Price, the Whisperer (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201280` | Sheila Mezarin (G2) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `201286` | Sigrid Bekker (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201288` | Silvia Giovanni (G2) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `201290` | Sir Marriot D'Urban (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201309` | Spider-Killer (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201310` | Spiridonas (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201311` | Spleen, Georgio Gutterpunk (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201312` | Stanislava (G2) | Vampire | No `.gameAction(...)`; declares innate `.bleed(3)` + innate minion actions. | No Game Action |
| `201314` | Stefano Giovanni (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201319` | Stravinsky (G2) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `201322` | Suhailah (G2) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `201327` | Sutekh, The Dark God (G2) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `201331` | Synesios (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201337` | Talley, The Hound (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201340` | Tansu Bekir (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201345` | Tariq, The Silent (G2 ADV) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201344` | Tariq, The Silent (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201353` | Tegyrius, Vizier (G2 ADV) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201352` | Tegyrius, Vizier (G2) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `201355` | Tereza Rostas (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201357` | Terrence (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201359` | Terry (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200167` | The Baron (G2) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `201285` | The Siamese (G2) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `201360` | Thelonius (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201363` | Theo Bell (G2 ADV) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `201362` | Theo Bell (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201364` | Theron (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201365` | Thetmes, Caliph of Alamut (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201367` | Thomas Steed, The Angry (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201378` | Tom (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201380` | Tommy (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201383` | Tori Longwood (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201389` | Truman (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201391` | Tsigane (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201400` | Ublo-Satha (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201412` | Unre, Keeper of Golgotha (G2) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `201413` | Ur-Shulgi, The Shepherd (G2) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `201420` | Vaclav Petalengro (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201425` | Vanessa (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201427` | Vasantasena (G2) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `201428` | Vasilis, The Traitor of Don Cruez (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201432` | Vedel Esbreno (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201439` | Victor Gerard (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201441` | Victor Revell, Loyalist (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201442` | Victor Tolliver (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201443` | Victoria (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201444` | Victoria Ash (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201448` | Vincent Day, Paladin and Paragon (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201449` | Violet Tremain (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201451` | Virgil (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201455` | Vittorio Giovanni (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201458` | Volker, The Puppet Prince (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201460` | Vulture (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201464` | Watenda (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201466` | Wendy Wade (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201468` | Wilhelm Waldburg (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201473` | Wolf Valentine (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201475` | Wren (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201489` | Yong-Sun, Harmonist (G2 ADV) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201488` | Yong-Sun, Harmonist (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201490` | Yorik (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201495` | Yusuf, Scribe of Alamut (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201497` | Zachary (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201500` | Zahir, Hand of the Silsila (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201509` | Z\u00f6e (G2) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |

</details>


<details>
<summary>Vampires Group 3 — 261 cards (source: StandardCardsVampiresGroup3.java)</summary>

Source: [StandardCardsVampiresGroup3.java](../vtes-engine/src/main/java/net/vekn/vtes/cards/StandardCardsVampiresGroup3.java)

| ID | Card | Type | Notes | Status |
|---|---|---|---|---|
| `200012` | Adelaide Davis (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200017` | Aeron (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200041` | Alan Sovereign (G3 ADV) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200040` | Alan Sovereign (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200044` | Alejandro Aguirre (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200052` | Alfred Benezri (G3 ADV) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200051` | Alfred Benezri (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200053` | Ali Kar (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200056` | Allison Maller (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200057` | Allonzo Montoya (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200058` | Almiro Suarez (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200061` | Alonzo Guillen (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200072` | Amelia, The Blood Red Tears (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200075` | Ana Rita Monta\u00f1a (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200078` | Anastasz di Zagreb (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200094` | Angelo (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200103` | Annabelle Triabell (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200110` | Antoinette, She Who Watches (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200115` | Antonino (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200118` | Antonio Veradas (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200128` | Ardan Lane (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200137` | Aristotle de Laurent (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200139` | Arnold Simpson (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200165` | Banjoko (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200166` | Barbaro Lucchese (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200171` | Barth (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200184` | Beckett (G3 ADV) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200183` | Beckett (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200204` | Blackhorse Tanner (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200211` | Bobby Lemon (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200213` | Boss Callihan (G3 ADV) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200212` | Boss Callihan (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200214` | Bothwell (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200224` | Brunhilde (G3 ADV) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200223` | Brunhilde (G3) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `200248` | Carna, The Princess Witch (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200252` | Casino Reeds (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200255` | Castiel (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200256` | Catherine du Bois (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200266` | Charice Fontaigne (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200274` | Christopher Houghton (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200276` | Clarissa Steinburgen (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200284` | Cock Robin (G3) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `200285` | Cohn Rose (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200299` | Creamy Jade (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200302` | Cristos Mantigo (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200317` | Danielle Diron (G3 ADV) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200316` | Danielle Diron (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200324` | Darva Felispa (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200326` | David Morgan, The Scourge (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200329` | Dela Eden (G3) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `200332` | Delizbieta of the Dark Eyes (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200342` | Diana Vick (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200351` | Doctor Streck (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200373` | Dr. Allan Woodstock (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200374` | Dr. Douglas Netchurch (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200379` | Dr. Julius Sutphen (G3 ADV) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200378` | Dr. Julius Sutphen (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200396` | Earl (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200400` | Eddie Gaines (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200401` | Edith Blount (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200402` | Edward Neally (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200403` | Edward Vignes (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200406` | Ehrich Weiss (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200407` | Elena Gutierrez (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200408` | Elena Mendoza Vasquez (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200414` | Elizabeth Dimitros (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200415` | Elizabeth Westcott (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200417` | Ellison Humboldt (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200418` | Ember Wright (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200420` | Emerson Wilkershire III (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200422` | Enam (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200423` | Enid Blount (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200428` | Erebus (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200431` | Erichtho (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200434` | Erlik (G3) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `200436` | Esau (G3) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `200442` | Eugenio Estevez (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200444` | Evan Klein (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200448` | Eze, The Demon Prince (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200449` | Ezekiel, Lord of Montreal (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200456` | Falhu Shibaba (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200462` | Feo Ramos (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200470` | Fleurdumal (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200499` | Gemini (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200500` | General Perfidio D\u00edos (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200503` | Gengis (G3 ADV) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200502` | Gengis (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200504` | Genina, The Red Poet (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200510` | Gerard Rafin (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200526` | Glycon (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200532` | Gracis Nostinus (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200552` | Gustavo Morales (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200564` | Hanna Redmonds (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200574` | Harry Reese (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200575` | Hartmut Stover (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200587` | Helena (G3 ADV) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200586` | Helena (G3) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `200589` | Henri Lavenant (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200590` | Henry Taylor (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200595` | Hester Reed (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200604` | Horatio Ballard (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200606` | Horrock (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200608` | Hrothulf (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200624` | Ignazio Giovanni (G3) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `200629` | Ilyana Ravidovich (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200633` | Ingram Frizer (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200639` | Ira Rivers (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200651` | J. Oswald "Ozzy" Hyde-White (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200661` | Jacob, The Glitch (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200667` | Jalan-Aajav (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200677` | Jara Drory (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200678` | Jaroslav Pascek (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200679` | Jason, The World's Voice (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200692` | Jeremiah Noble (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200694` | Jeremy MacNeil (G3 ADV) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200693` | Jeremy MacNeil (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200695` | Jeremy Talbot (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200698` | Jesse Menks (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200701` | Jes\u00fas Alcal\u00e1 (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200708` | Joaquin Murietta (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200716` | John Paleologus (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200724` | Joseph O'Grady (G3) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `200726` | Joshua Tarnopolski (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200733` | Juggler (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200736` | Julio Martinez (G3) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `200742` | Kahina the Sorceress (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200758` | Karsh (G3 ADV) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200757` | Karsh (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200762` | Katarina Kornfeld (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200764` | Katherine Stoddard (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200766` | Kazimir Savostin (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200776` | Khalid (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200779` | Khalu (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200785` | Kisha Bhimji (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200794` | Krid (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200795` | Kurt Densch (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200798` | Kyoko Shinsegawa (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200803` | Ladislas Toth, The Torch (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200812` | Lana Butcher (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201622` | Len Konopka (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200834` | Lia Milliner (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200835` | Lille Haake (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200839` | Lisa Noble (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200840` | Lisandro Giovanni (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200853` | Lord Ashton (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200868` | Lucas Halton (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200872` | Lucina (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200873` | Lucinde, Alastor (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200896` | Madame Guil (G3) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `200904` | Maldavis (G3 ADV) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200903` | Maldavis (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200909` | Marcel de Breau (G3) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `200916` | Marcus Vitel (G3 ADV) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200915` | Marcus Vitel (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200923` | Maria Stone (G3 ADV) | Vampire | No `.gameAction(...)`; declares innate `.strength(0)` + innate minion actions. | No Game Action |
| `200922` | Maria Stone (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200926` | Mariano Pomposo (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200927` | Marie Faucigny (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200931` | Marino Reymundo V\u00e1squez (G3) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `200935` | Maris Streck (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200937` | Mark Decker (G3) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `200939` | Marlena (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200942` | Marthe Dizier (G3) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `200943` | Martin Franckel (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200952` | Masika St. John (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200957` | Matata (G3) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `200958` | Mateusz Gryzbowsky (G3) | Vampire | No `.gameAction(...)`; declares innate `.strength(3)` + innate minion actions. | No Game Action |
| `200966` | Maxwell (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200967` | Mazz (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200976` | Menele (G3 ADV) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200975` | Menele (G3) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `200982` | Michael Luther (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200985` | Midget (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200987` | Miguel Santo Domingo (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200990` | Milo, The Invisible Horror (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200992` | Mina Grotius (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201001` | Mithras (G3) | Vampire | No `.gameAction(...)`; declares innate `.bleed(3)`, innate `.strength(2)` + innate minion actions. | No Game Action |
| `201006` | Montano (G3) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `201014` | Mouse (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201029` | Nadima (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201030` | Nahir (G3) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `201040` | Nedal, The Careless (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201055` | Nicholas Chang (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201075` | Olga Triminov (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201076` | Oliver Thrace (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201087` | Owain Evans, The Wanderer (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201111` | Persia, The Beautiful Statue (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201125` | Pieter van Dorn (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201126` | Piotr Andreikov (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201135` | Pug Jackson (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201142` | Quentin King III (G3 ADV) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201141` | Quentin King III (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201144` | Quincy, The Trapper (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201148` | Rachel Brandywine (G3) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `201170` | Rebekah (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201196` | Rodolfo (G3) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `201198` | Roger Farnsworth (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201204` | Rosa Mart\u00ednez (G3) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `201212` | Ruth McGinley (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201218` | Sabrina (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201222` | Saiz (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201232` | Sandra White (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201234` | Sanjo (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201239` | Sarah Raines (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201251` | Scarlet Carson O'Toole (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201261` | Selena (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201289` | Sir Henry Johnson (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201291` | Sir Ralph Hamilton (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201294` | Sister Evelyn (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201296` | Skryta Zyleta (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201299` | Smallpox Griet (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201302` | Sobayifa (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201304` | Soldat (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201307` | Sophia Watson (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201317` | Steve Booth (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201326` | Sundown (G3 ADV) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201325` | Sundown (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201328` | Suzanne Kadim (G3) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `201333` | Szechenyi Jol\u00e1n, Mother of Horrors (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201258` | S\u00e9bastien Goulet (G3 ADV) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201257` | S\u00e9bastien Goulet (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201335` | Tabitha Fisk (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201338` | Tammy Walenski (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201343` | Tarbaby Jack (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201350` | Tayshawn Kearns (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201354` | Teresita, The Godmother (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201356` | Terrell Harding (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200287` | The Colonel (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201205` | The Rose (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201375` | Tobias Smith (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201377` | Tock (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201381` | Tony (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201384` | Torvus Bloodbeard (G3) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `201393` | Tupdog (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201397` | Tyler (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201407` | Una (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201408` | Uncle George (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201423` | Valkyrie (G3) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `201424` | Valois Sang, The Watcher (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201434` | Velya, The Flayer (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201435` | Venere Carboni (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201445` | Victorine Lafourcade (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201454` | Virstania, The Great Mother (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201456` | Vlad Tepes (G3) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `201461` | Wah Chun-Yuen (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201465` | Weirich Waldburg (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201469` | William Biltmore (G3) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `201474` | Wolfgang (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201478` | Xaviar (G3 ADV) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201477` | Xaviar (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201483` | Yasmin the Black (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201486` | Yazid Tamari (G3 ADV) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201485` | Yazid Tamari (G3) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `201487` | Yitzak (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201492` | Yseult (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201496` | Yvette, The Hopeless (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201502` | Zayyat, The Sandstorm (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201505` | Zhara (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201507` | Zip (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200439` | \u00c9tienne Fauberge (G3) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |

</details>


<details>
<summary>Vampires Group 4 — 416 cards (source: StandardCardsVampiresGroup4.java)</summary>

Source: [StandardCardsVampiresGroup4.java](../vtes-engine/src/main/java/net/vekn/vtes/cards/StandardCardsVampiresGroup4.java)

| ID | Card | Type | Notes | Status |
|---|---|---|---|---|
| `200002` | Aaron Bathurst (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200006` | Abebe (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200008` | Abiku (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200009` | Abu Nuwasi (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200011` | Adana de Sforza (G4) | Vampire | No `.gameAction(...)`; declares innate `.bleed(3)` + innate minion actions. | No Game Action |
| `200013` | Adhiambo (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200018` | Afifa, The Herald (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200023` | Agru Kabera (G4) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `200026` | Aimee Laroux (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200032` | Aiyana, The Wolfcatcher (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200034` | Aksinya Daclau (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200037` | Al-Muntaquim, The Avenger (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200046` | Alessandro Garcia (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200050` | Alexis Sorokin (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200054` | Alicia Barrows (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201575` | Alicia Cortez (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200059` | Almodo Giovanni (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200065` | Amaravati (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200066` | Amavi (G4) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `200073` | Amenophobis (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200085` | Andrew Emory (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200086` | Andrew Stuart (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200087` | Andy (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200099` | Ankh-sen-Sutekh (G4) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `200108` | Antara (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200109` | Antoine, The Lost (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200111` | Antoinette Dubois (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200116` | Antonio d'Erlette (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200114` | Ant\u00f3n de Concepci\u00f3n (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200122` | Apache Jones (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200129` | Aredhel (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200130` | Aren, Priest of Eshu (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200138` | Armin Brenner (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200141` | Arriette Sylla (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200147` | Assad Salhoum (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200151` | Axel Von Anders (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200153` | Ayo Igoli (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200154` | Azaneal (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200158` | Babalawo Alafin (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200164` | Baldesar Rossellini (G4) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `200168` | Baron Dieudonne (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200175` | Basir (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200177` | Batsheva (G4 ADV) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200176` | Batsheva (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200182` | Beauregard Krueller (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200185` | Beetleman (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200187` | Bela Kardoza (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200188` | Belle Equitone (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200189` | Benedict Giovanni, Agent (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200191` | Bernard, the Scourge (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200192` | Bertrand d'Anjou (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200197` | Bill Butler (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200200` | Black Annis (G4) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `200202` | Black Lotus (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200203` | Black Wallace (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200207` | Blister (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200208` | Bloodfeud (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200218` | Brian Thompson (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200222` | Bruce de Guy (G4) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `200228` | Bupe Kuila (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200231` | Cagliostro, The Grand Copht (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200237` | Callirus (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200238` | Calvin Cleaver (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200247` | Carmine Giovanni (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200250` | Caroline Bishops (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200254` | Cassandra Langely, The Waif (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200257` | Cedric (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200263` | Cesewayo (G4 ADV) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200262` | Cesewayo (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200267` | Charlie Tyne (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200269` | Chaundice (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200283` | Clifton Derrik (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200288` | Conrad Adoula (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200293` | Count Germaine (G4 ADV) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200292` | Count Germaine (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200296` | Count Vladimir Rustovitch (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200300` | Cristobal Ghiberti (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200305` | Cybele (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200307` | Cyscek (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200259` | C\u00e9leste Lamontagne (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200261` | C\u00e9sar Holfield (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200308` | Daliah (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200311` | Dame Hollerton (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200325` | Darvag, The Butcher of Rus (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200337` | DeSalle (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200333` | Demdemeh (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200336` | Denette Stensen (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200340` | Devyn (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200347` | Dirk (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200350` | Dmitri Borodin (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200353` | Dolie (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200359` | Dominique Santo Paulo (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200363` | Don Michael Antonio Giovanni (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200366` | Donatello Giovanni (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200372` | Doyle Fincher (G4) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `200377` | Dr. John Dee (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200384` | Dr. Sutton Gassaway (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200388` | Droescher One-Eye (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200390` | Drusilla Euphemia (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200391` | Duality (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200393` | Durga Syn (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200399` | Echo (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200404` | Effie Lowery (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200409` | Elihu (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200413` | Elizabeth Conde (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200424` | Enkidu, The Noah (G4) | Vampire | No `.gameAction(...)`; declares innate `.strength(3)` + innate minion actions. | No Game Action |
| `200427` | Epikasta Rigatos (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200429` | Eric Kressida (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200435` | Ermenegildo, The Rake (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200437` | Esoara (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200441` | Eugene (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200443` | Eurayle Gelasia Mylonas (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200445` | Evan Rogers (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200447` | Evil Jensen (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200451` | Ezra Hawthorne (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200452` | Fabrizia Contreraz (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200453` | Fahd al-Zawba'a (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200455` | Fakir al Sidi (G4) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)`, innate `.strength(2)` + innate minion actions. | No Game Action |
| `200458` | Father Juan Carlos (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200468` | Fish (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200471` | Florentina Lengauer (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200472` | Fode Kourouma (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200473` | Foureyes (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200475` | Francis Milliner (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200480` | Frank Litzpar (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200481` | Frank Weisshadel (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200485` | Frondator (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200484` | Fr\u00e8re Marc (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200488` | Gabriel de Cambrai (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200493` | Ganhuru (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200494` | Garret (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200505` | Gentha Shale (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200511` | Gharston Roland (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200514` | Giangaleazzo, The Traitor (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200530` | Gotsdam, The Tired Warrior (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200535` | Gravitnir (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200536` | Greensleeves (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200542` | Gualtiero Ghiberti (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200543` | Guedado (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200545` | Guillaume Giovanni (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200546` | Guillermo Arsuaga (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200547` | Gunnar (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200549` | Gustaphe Brunnelle (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200550` | Gustav Breidenstein (G4) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `200556` | Gwyedd (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200561` | Halim Bey (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200568` | Hardestadt (G4) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)`, innate `.strength(3)` + innate minion actions. | No Game Action |
| `200571` | Harold Tanner (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200572` | Harold Zettler, Pentex Director (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200576` | Hasani (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200578` | Hazimel (G4) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `200582` | Hector Trelane (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200584` | Hektor (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200591` | Herbert Westin (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200592` | Hermana Hambrienta Mayor (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200593` | Hermana Hambrienta Menor (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200596` | Hezekiah Rutledge (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200600` | Homa (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200602` | Honorine Ateba (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200612` | Hukros (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200613` | Humo (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200618` | Ibn Khaldun, Scholar (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200619` | Icarus, The Manchurian (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200621` | Idrissa (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200627` | Ilias cel Frumos (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200636` | Iniko, The Black Lion (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200638` | Inyanga (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200644` | Isanwayen (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200645` | Ismitta (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200646` | Isouda de Blaise (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200655` | Jack Drake (G4) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `200658` | Jackie (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200660` | Jackson Asher (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200663` | Jacob Fermor (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200664` | Jacques Molay (G4) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `200665` | Jaggedy Andy (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200671` | Jane Sims (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200673` | Janey Pickman (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200674` | Janine (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200675` | Jann Berger (G4) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `200676` | Janni (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200683` | Jayne Jonestown (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200686` | Jefferson Foster (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200687` | Jeffrey Mullins (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200688` | Jenna Cross (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200691` | Jephta Hester (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200696` | Jeremy "Wix" Wyzchovsky (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200702` | Jezebelle (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200704` | Jibade el-Bahrawi (G4 ADV) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200703` | Jibade el-Bahrawi (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200710` | Joe "Boot" Hill (G4) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `200711` | Johan Wrede (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200713` | Johannes Castelein (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200717` | Jonathan Gursel (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200720` | Josef von Bauren (G4) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `200721` | Joseph Cambridge (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200707` | Jo\u00e3o Bil\u00e9 (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200731` | Jubal (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200738` | Juniper (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200740` | Justine Chen, Innocent (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200743` | Kai Simmons (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200747` | Kamaria (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200748` | Kamau Jafari (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200750` | Kamiri wa Itherero (G4 ADV) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200749` | Kamiri wa Itherero (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200759` | Kashan (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200763` | Kateline Nadasdy (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200767` | Keith Moody (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200772` | Kenyatta (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200784` | Kiradin (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200787` | Klaus Konrecht (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200790` | Konrad Fleischer (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200800` | L'\u00c9puisette (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200804` | Lady Constancia (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200805` | Lady Zara Slatikov (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200806` | Laecanus (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200807` | Laika (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200813` | Langa (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200815` | Laszlo Mirac (G4) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `200818` | Layla bint-Nadr (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200822` | Lazarus James (G4) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `200827` | Lectora (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200829` | Leila Monroe (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200831` | Leo Washington (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200833` | Lernean (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200837` | Lin Jun (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200845` | Little Willie (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200847` | Lizette (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200851` | Loonar (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200852` | Lord Aaron Wesley Wilkshire (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200857` | Lord Vauxhall (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200859` | Lorrie Dunsirn (G4) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `200860` | Louhi (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200863` | Louis Fortier (G4 ADV) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200862` | Louis Fortier (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200861` | Louis de Maisonneuve (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200864` | Luanda Magere (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200866` | Luc (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200867` | Luca Italicus (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200871` | Lucian, the Perfect (G4) | Vampire | No `.gameAction(...)`; declares innate `.bleed(4)` + innate minion actions. | No Game Action |
| `200877` | Lucubratio (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200878` | Lucy Markowitz (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200880` | Lukas (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200881` | Luke Fellows (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200882` | Lula Burch (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200884` | Lumumba (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200890` | Lutz von Hohenzollern (G4) | Vampire | No `.gameAction(...)`; declares innate `.bleed(3)` + innate minion actions. | No Game Action |
| `200895` | Macoute (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200900` | Malabranca (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200905` | Malgorzata (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200906` | Mamadou Keita (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200917` | Margaret Milliner (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200918` | Margarite (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200921` | Marguerite Foccart (G4 ADV) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200920` | Marguerite Foccart (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200930` | Mariel St. John (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200933` | Marion French (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200938` | Marla Kenyon (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200941` | Marta (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200947` | Mary Johnson (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200953` | Maskini (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200954` | Massassi (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200955` | Mata Hari (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200962` | Matthew Romans (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200964` | Maureen, Dark Priestess (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200971` | Melinda Galbraith (G4 ADV) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200970` | Melinda Galbraith (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200977` | Meno Ngari (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200981` | Michael diCarlo (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200996` | Misrak (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200999` | Mistress Fanchon (G4) | Vampire | No `.gameAction(...)`; declares innate `.bleed(3)` + innate minion actions. | No Game Action |
| `201002` | Mitru the Hunter (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201005` | Monique Kim (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201010` | Morel (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201011` | Morlock (G4) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `201012` | Morrow the Sage (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201013` | Mosfair (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201015` | Mowgli (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201016` | Mr. Noir (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201018` | Mugur Sabau (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201019` | Muhandis (G4) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `201020` | Muhsin Samir (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201021` | Mukhtar Bey (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201023` | Muricia (G4) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `201026` | Mustafa, The Heir (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201032` | Nails (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201033` | Nakhthorheb (G4) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `201035` | Nana Buruku (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201036` | Nangila Were (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201041` | Neel Ramanathan (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201043` | Neferu (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201044` | Nehemiah (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201046` | Neighbor John (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201050` | Nestor Kaba (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201056` | Nickolai, The Survivor (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201057` | Nicomedes (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201063` | Nkechi (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201064` | Nkule Galadima (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201066` | Nostoket (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201068` | Nunzio Giovanni (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201074` | Old Neddacka (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201078` | Olugbenga (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201081` | Omme Enberbenight (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201082` | Onaedo (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201084` | Orlando Oriundus (G4) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `201086` | Otieno (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201091` | Panya, The Wicked (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201097` | Patrick (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201100` | Paul Cordwood (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201102` | Paul Forrest, False Prophet (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201104` | Paulo de Castille (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201110` | Persephone Tar-Anis (G4) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `201113` | Petaniqua (G4 ADV) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `201112` | Petaniqua (G4) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `201116` | Petra (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201119` | Phagian (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201120` | Pherydima (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201123` | Phillipe Rigaud (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201128` | Polly Kay Fisher (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201132` | Prejudice (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201133` | Preston Varrick (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201134` | Primo Giovanni (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201147` | Rabbat, The Sewer Goddess (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201150` | Radu Bistri (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201151` | Rafael de Corazon (G4) | Vampire | No `.gameAction(...)`; declares innate `.bleed(3)` + innate minion actions. | No Game Action |
| `201154` | Rain (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201160` | Randall (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201161` | Randel, The Coward (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201163` | Ransam, The Old Man (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201164` | Raphael Catarari (G4) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `201165` | Raphaela Giovanni (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201167` | Rashiel (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201172` | Redbone McCray (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201176` | Reginald Moore (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201179` | Renenet (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201181` | Reverend Adams (G4 ADV) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201180` | Reverend Adams (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201183` | Reverend Djoser Jones (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201185` | Reza Fatir, The Dark Angel (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201189` | Rico Loco (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201192` | Robert Price (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201193` | Robin Withers (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201194` | Rocia (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201195` | Roderick Phillips March (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201197` | Rodrigo (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201203` | Rosa Hern\u00e1ndez (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201206` | Rosemarie (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201215` | Ryder (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201216` | Ryszard (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201220` | Sahana (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201221` | Sahira Siraj (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201226` | Salvador Garcia (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201248` | Saulot, The Wanderer (G4) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)`, innate `.strength(2)` + innate minion actions. | No Game Action |
| `201250` | Sayshila (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201252` | Schuyler (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201254` | Sean Andrews (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201255` | Sean Rycek (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201263` | Sennadurek (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201265` | Seren Sukardi (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201268` | Servius Marius Pustula (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201270` | Sha-Ennu (G4) | Vampire | No `.gameAction(...)`; declares innate `.bleed(3)` + innate minion actions. | No Game Action |
| `201273` | Shahid (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201277` | Shasa Abu Badr (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201278` | Shawnda Dorrit (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201295` | Skidmark (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201300` | Smash (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201303` | Socrate Cidibe (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201305` | Solomon Batanea (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201306` | Sonja Blue (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201308` | Spider (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201313` | Stavros (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201318` | Stick (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201324` | Sundervere, The Devil Brahmin (G4) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `201334` | T.J. (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201339` | Tangin\u00e9 (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201342` | Tarautas (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201348` | Tatiana Stepanova, Alastor (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201349` | Tatu Sawosa (G4) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `201351` | Tears, The Dark Pierrot (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201358` | Terrifisto (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200783` | The Kikiyaon (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201366` | Thomas De Lutrius (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201369` | Thomasso Ghiberti (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201370` | Thucimia (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201374` | Titus Camille (G4) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `201376` | Toby (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201379` | Tomaine (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201382` | Topaz (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201387` | Troglodytia (G4) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `201388` | Troius (G4) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `201390` | Tryphosa (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201392` | Tsunda (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201399` | Ubende (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201401` | Uchenna (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201402` | Ugadja (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201403` | Ulrike Rothbart (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201406` | Umdava (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201414` | Urenna Bunu (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201416` | Uriel (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201417` | Urraca (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201418` | Uta Kovacs (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201419` | Uzoma (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201422` | Valerius Maior, Hell's Fool (G4 ADV) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201421` | Valerius Maior, Hell's Fool (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201426` | Vardar Vardarian (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201431` | Vassily Taltos (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201440` | Victor Pelletier (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201452` | Virginie, Prodigy (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201463` | Wamukota (G4) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `201467` | White Lily (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201479` | Xendil Charmer (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201484` | Yavu Matebo (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201491` | Ysador the Foul (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201494` | Yuri Kerezenski (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201506` | Zhenga (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201511` | Zygodat (G4) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |

</details>


<details>
<summary>Vampires Group 5 — 226 cards (source: StandardCardsVampiresGroup5.java)</summary>

Source: [StandardCardsVampiresGroup5.java](../vtes-engine/src/main/java/net/vekn/vtes/cards/StandardCardsVampiresGroup5.java)

| ID | Card | Type | Notes | Status |
|---|---|---|---|---|
| `200005` | Abdelsobek (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200010` | Accorri Giovanni (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200024` | Ahmose Chambers (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200025` | Aidan Lyle (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200027` | Aimery Methuin (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200028` | Aisata Swanou (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200030` | Aisha az-Zahra (G5) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `200038` | Al-Muntathir, God's Witness (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200043` | Aleister Crowley (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200047` | Alex Camille (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200048` | Alex Wilkins (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200055` | Allanyan Serata (G5) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `200060` | Alonso Petrodon (G5) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `200062` | Alu (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200067` | Amber (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201512` | America Johnson (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200080` | Andre LeRoux (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200081` | Andr\u00e9 the Manipulator (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200097` | Anjalika Underwood (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200104` | Annazir (G5) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `200105` | Anne-Marie Bourgeois, Inconnu Recruiter (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200123` | Apolonia Czarnecki (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200124` | Appius Claudius Corvus (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200131` | Ariadne (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200132` | Ariane (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200133` | Arianne, The Conqueror (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200140` | Arnulf Jormungandrsson (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200142` | Art Morgan (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200144` | Arthur Denholm (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200145` | Asguresh (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200146` | Ash Harrison (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200157` | Baba Yaga, the Iron Hag (G5) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)`, innate `.strength(2)` + innate minion actions. | No Game Action |
| `200160` | Badr, Shadow of Granada (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200163` | Bakr (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200169` | Baroque (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200186` | Bela (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200190` | Benjamin Rose (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200193` | Beth Malcolm (G5) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `200194` | Bethany Ray (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200209` | Bloody Mary (G5) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `200227` | Bulscu (G5 ADV) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `200226` | Bulscu (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200230` | C.J. (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200244` | Carlak (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200246` | Carmen (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200249` | Carolina V\u00e1lez (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201513` | Charles Delmare (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200270` | Chavi Oraczko (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200277` | Claudia (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200279` | Claudio Severino (G5 ADV) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200278` | Claudio Severino (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200280` | Claus Wegener (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200282` | Clea Auguste d'Holford (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201514` | Conchita Morales (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200297` | Count Zaroff (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200303` | Crow (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200319` | Danylo (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201640` | Darius Shirazi (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200321` | Dark Selina (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200322` | Darlene Killian (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200327` | De Sade (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200344` | Diego Giovanni (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200348` | Djuhah, The Bronze Bow (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200349` | Dmitra Ilyanova (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200360` | Don Caravelli (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200361` | Don Cerro (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200365` | Donald Cargill (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200380` | Dr. Lawrence Mayhew (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200381` | Dr. Morrow, The Skindoctor (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200383` | Dr. Solomon Grey (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200389` | Drozodny (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200410` | Elimelech the Twice-Damned (G5) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)`, innate `.strength(2)` + innate minion actions. | No Game Action |
| `200421` | Emily Carson (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200430` | Eric Milliner (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200454` | Fairuza (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200460` | Federico di Padua (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200463` | Fergus Alexander (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200482` | Freddy Gage (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200486` | Fustuk (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200489` | Gabrielle di Righetti (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200492` | Ganesh (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200496` | Gatjil Munyarryun (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200497` | Gavrylo (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200498` | Gem Ghastly (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200507` | Gerald FitzGerald (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200508` | Gerald Windham (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200515` | Gianmaria Giovanni (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200521` | Giovanni del Georgio (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200527` | Gold Pan Dan (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200531` | Gracetius (G5) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `200533` | Graham Gottesman (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201515` | Guggenheim (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200553` | Gwen Brand (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200555` | Gwendolyn Fleming (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200559` | Hafsa, The Watcher (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200560` | Hagar Stone (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200562` | Hamid Mansour (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200580` | Hecate (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200599` | Hiram "Hide" DeVries (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200601` | Honest Abe (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200640` | Irena (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200641` | Iris Bennett (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200650` | Izhim abd Azrael (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200657` | Jack Tredegar (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200668` | Jamal (G5) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `200672` | Janet Langer (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200682` | Jayakumar (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200712` | Johann Matheson (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200714` | Johannes Worringen (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200722` | Joseph DiGiaccomo (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200723` | Joseph Fischer (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200741` | Kabede Maru (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200744` | Kalila (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200753` | Karen Suadela (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200754` | Karif al Numair (G5) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)`, innate `.strength(2)` + innate minion actions. | No Game Action |
| `200765` | Kay Polerno (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200768` | Keller Thiel (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200775` | Kestrelle Hayes (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200799` | Kyrylo (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201516` | Lady Vadislava (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200816` | Laura Goldman (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200836` | Lillian (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200838` | Lindsay Yates (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200841` | Lis\u00e9 (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200848` | Lodin (Olaf Holte) (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200854` | Lord Ephraim Wainwright (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200855` | Lord Fianna (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201517` | Lord Leopold Valdemar (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200856` | Lord Tremere (G5) | Vampire | No `.gameAction(...)`; declares innate `.bleed(3)` + innate minion actions. | No Game Action |
| `200858` | Lorenzo Detuono (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200865` | Lubomira Hradok (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200879` | Ludmijla Rakoczy (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200885` | Luna Giovanni (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200893` | Lynn Thompson (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200894` | MacAlister Marshall (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200902` | Malcolm (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200912` | Marcia Felicia Licinia (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200919` | Marge Khan (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200946` | Mary Anne Blaire (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200949` | Masdela (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200956` | Matasuntha (G5) | Vampire | No `.gameAction(...)`; declares innate `.strength(3)` + innate minion actions. | No Game Action |
| `200983` | Michaela (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200984` | Mictlantecuhtli (G5) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `200986` | Miguel Cordovera (G5) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `200991` | Mimir (G5) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `201003` | Monica Chang (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201007` | Montecalme (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201008` | Monty Coven (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201009` | Mordechai Ben-Nun (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200974` | M\u00e9lusine d'Anjou (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201049` | Nergal (G5 ADV) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201048` | Nergal (G5) | Vampire | No `.gameAction(...)`; declares innate `.bleed(3)` + innate minion actions. | No Game Action |
| `201053` | Ngozi Ekwensu (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201054` | Nichodemus (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201062` | Nizzam al-Latif (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201070` | Obaluaye (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201072` | Ogwon (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201083` | Ondine "Boudicca" Sinclair (G5) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `201085` | Osric Vladislav (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201092` | Paolo Sardenzo (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201093` | Papa Legba (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201099` | Paul Calderone (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201105` | Pavlo (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201106` | Pearl (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201107` | Pedrag Hasek (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201109` | Pentweret (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201518` | Percival (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201118` | Phaedyme (G5) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `201122` | Philippe de Marseilles (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201129` | Porphyrion (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201131` | Portia (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201138` | Qawiyya el-Ghaduba (G5) | Vampire | No `.gameAction(...)`; declares innate `.strength(3)` + innate minion actions. | No Game Action |
| `201166` | Rashid Stockton (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201168` | Rathmere (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201177` | Reiner Stoschka (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201191` | Righteous Endeavor (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201519` | Rurik Rakoczy (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201211` | Rusticus (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201213` | Rutor (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201214` | Ruxandra (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201223` | Sajid al Misbah (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201235` | Santaleous (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201247` | Saul Meira (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201267` | Sergei Voshkov, The Eye (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201269` | Seterpenre (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201271` | Shaggydog (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201279` | Sheela Na Gig (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201282` | Shemti (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201283` | Sheva Carr (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201284` | Shiloh Marie, Vengeance (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201293` | Sisocharis (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201297` | Skulk (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201298` | Slag (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201315` | Stephen Bateson (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201316` | Stephen Milliner (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201320` | Strohmann (G5) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `201321` | Styles Margs (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201323` | Sukainah (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201332` | Synner-G (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201336` | Talbot (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201341` | Tara (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201346` | Tarrence Moore (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200101` | The Ankou (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200127` | The Arcadian (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200242` | The Capuchin (G5) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `200385` | The Dracon (G5) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)`, innate `.strength(3)` + innate minion actions. | No Game Action |
| `200968` | The Medic (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201361` | Themistocles (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201373` | Titi Camara (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201385` | Toy (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201398` | Tyler McGill (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201409` | Undele (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201410` | Unmada (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201429` | Vasiliy Vasilevich (G5) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `201430` | Vasily (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201436` | Verbruch (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201438` | Victor Donaldson (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201446` | Vidal Jarbeaux (G5) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `201447` | Viktor, The Night General (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201459` | Volo (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201462` | Walker Grimes (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201470` | William Thorbecke (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201482` | Xipe Totec (G5) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `201501` | Zane (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201504` | Zelios (G5) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `201510` | Zubeida (G5) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |

</details>


<details>
<summary>Vampires Group 6 — 317 cards (source: StandardCardsVampiresGroup6.java)</summary>

Source: [StandardCardsVampiresGroup6.java](../vtes-engine/src/main/java/net/vekn/vtes/cards/StandardCardsVampiresGroup6.java)

| ID | Card | Type | Notes | Status |
|---|---|---|---|---|
| `201661` | "Coach" Tyrone Soros (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201725` | "Mother" Anja Giovanni (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201733` | Aaradhya, The Callous Tyrant (G6) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `201734` | Abderrahim, Death's Hand (G6) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `200007` | Abid bin Haji, Scholar of Mirrors (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201623` | Abraham DuSable (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201634` | Abraham Mellon (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201635` | Adelino Da Silva (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201636` | Adisa (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200015` | Adri, The Seeker (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201664` | Adrino Manauara (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201735` | Aelswith, The Irresistible (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201736` | Agnieszka, Tempter of Legions (G6) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `201708` | Aintzane Arriaga (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201737` | Aitana, The Unholy (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200039` | Alab\u00e1strom (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200042` | Alcoan (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201717` | Alek K\u00f6nig (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201529` | Alexa Draper (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201530` | Alexander Silverson (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201738` | Algirdas, The Solar Prophet (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201531` | Alice Chen (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201576` | Aline G\u00e4deke (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201577` | Aluc Romas de Leon (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201624` | Amelia Locke (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201532` | Andi Liu (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200089` | Angel Chavarria (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200093` | Angelique (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201657` | Anita Wainwright (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201693` | Annabelle Triabell (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201739` | Anousha, The Maniac (G6) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `200119` | Anu Diptinatpa (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201740` | Anxo Vilela (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201709` | Araceli "Celia" Rivera (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200134` | Ariel (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200136` | Arishat (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201655` | Arjun Shah (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201533` | Ashley (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201741` | Ashur-uballit, Son of the Abyss (G6) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `201578` | Asmin Kobane (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201579` | Atiena (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201534` | Aunt Linda (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201535` | Ayelech (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201637` | Ayse Dhanial (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200156` | Azrael (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201710` | Azucena (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201536` | Baixinho (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201537` | Belinde (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201524` | Benedito, a Lanterna (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201742` | Berenguela, The Vicious (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200195` | Bez Dunsirn (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201580` | Bijou (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201525` | Bituin (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201528` | Boles\u0142aw Gutowski (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201711` | Braden White (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201581` | Brandon Grime (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201667` | Branimira (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201538` | Bret Stryker (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200219` | Brigitte Mandisa (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201539` | Brock Sterling (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200229` | Byzar (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200241` | Cao Nguyen (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201521` | Casey Snyder (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201540` | Catalina Vega (G6) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `201626` | Cedrick Calhoun (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200264` | Chalcedony (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201541` | Chelsea Blake (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201542` | Chrysanthemum (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201638` | Chun Hei (G6) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `201669` | Clara Hjortsh\u00f8j (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201743` | Coco Thorn (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201543` | Colette (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201744` | Concordia (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200294` | Count Jocalo (G6) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `201745` | Crossbreaker (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201582` | Crystal Lynn (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201746` | Cyan Sin (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201729` | Dafina Hanganu (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201747` | Damian (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201639` | Daria (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201583` | Dario Ziggler (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200338` | Desiree Narayan, Anarch Historian (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201748` | Devorah (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200341` | Dhita Choudhair (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201584` | Doctor Morocco (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200356` | Domenic Giovanni (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201544` | Donny Kowalczyk (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200370` | Dorka (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200371` | Dovey Ebfwe (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200382` | Dr. Oliver Genet (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201546` | Dr. Stephen Norton (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201695` | D\u00f3nal O'Connor (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201730` | Egidia Arr\u00fa (G6) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `201749` | El Monse\u00f1or (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201585` | Elen Kamjian (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201586` | Elisha Tucker (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201750` | Eulogio S\u00e1nchez de los Reyes (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201627` | Evan Klein (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201587` | Farah Sarroub (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201588` | Faruq Abd al-Qadir (G6) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `201616` | Fiorenza Savona (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200469` | Flavia, Avenging Angel (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201547` | Fl\u00e1vio Gon\u00e7alves (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201751` | Fotini Katsikaris (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201696` | Fran\u00e7ois Villon (G6) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `201752` | Frau Sch\u00e4del (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200487` | Gabi (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201527` | Gabriel Tremblay (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201718` | Gebeyehu Abdu (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201548` | Gelasia Fotiou (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200512` | Ghede (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201617` | Gilbert Duane (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201753` | Glissando (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201712` | Gnaeus Aemilius Augustinus (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201754` | Gostoso (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201755` | Gra\u017cyna "Butcher" Olesi\u0144ska (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200537` | Greer Worder (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201589` | Greg Mazouni (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201522` | Grimgroth (G6) | Vampire | No `.gameAction(...)`; declares innate `.bleed(3)` + innate minion actions. | No Game Action |
| `200541` | Grotesque (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201642` | Gwenllian Arwyn (G6) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `200563` | Handsome Dan (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201590` | Hanna Nokelainen (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200570` | Harlan Graves (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201756` | Hekla "Bonecrusher" J\u00f3nasd\u00f3ttir (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201731` | Hel-Bl\u00e1 (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200585` | Helen Fairchild (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201591` | Hesha Ruhadze (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200598` | Hillanvale (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201719` | Hiromitsu Asano (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201720` | Holliday "Burgundy" Hall (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201549` | Horace Radcliffe (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201550` | Horst von Br\u00fchl (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201757` | Huldu, The Desecrator (G6) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `200615` | Iago Castille (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200630` | Imanna (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201592` | Indira (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201551` | In\u00eas Trist\u00e3o (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201523` | Jacques Rouge (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201628` | Jason "Son" Newberry (G6) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `200685` | Jean Lisle (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201593` | Jenny Silver (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201595` | Joaqu\u00edn de C\u00e1diz (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200725` | Josette (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200728` | Jozz (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201758` | J\u00fcrgen, The Libertine (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201596` | Kalinda (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201759` | Kalyani, Agent of Doom (G6) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `201713` | Kamaluddin (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201597` | Kamile Paukstys (G6) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `201621` | Karl Schrekt (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200756` | Karmenita Yoryari (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201598` | Kasim Bayar (G6) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `201604` | Kassandra Tassaki (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201552` | Kathy Glens (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201659` | Keegan (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201599` | Khadija Al-Kindi (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201760` | Khin Aye (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200781` | Khurshid (G6) | Vampire | No `.gameAction(...)`; declares innate `.strength(3)` + innate minion actions. | No Game Action |
| `201574` | Kuy\u00e9n (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200801` | La Viuda Blanca (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201643` | Lady Scarlett Churchill (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200808` | Lailah (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201553` | Larissa Moreira (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201554` | Lauren (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201761` | Lawbringer (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200828` | Legba (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201721` | Lenelle, Mambo of Birmingham (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201555` | Lenny Burkhead (G6) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `201526` | Leumeah (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201762` | Lika, The Purger (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201556` | Lloyd Brooks (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201763` | Loyiso, The Ruthless (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200888` | Lupo Giovanni (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200891` | Lydia, Grand Praetor (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201764` | Lyyli Y\u00f6syd\u00e4n (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200897` | Madeleine Giovanni (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201557` | Madison (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201633` | Maila (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200901` | Malachai (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200908` | Mambo Jeanne (G6) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `201600` | Marcel (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201722` | Marchesa Liliana (G6) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `201677` | Marialena (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200928` | Marie-Pierre (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201601` | Martina Srnankova (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200944` | Martino della Passaglia (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201714` | Mar\u00eda del Toro (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201630` | Mason Ha (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201602` | Massimiliano (G6) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `201558` | Massimo Falconi (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201631` | Mateo Garc\u00eda (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200959` | Mateusz Kazimirski, Biker of Blood (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200961` | Matthew (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201559` | Meaghan (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201603` | Melech (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201644` | Mickey Wheeler (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200988` | Mikael Birkholm (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201605` | Milton Fox (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201560` | Min-seo (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200997` | Missy Shillingford (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200998` | Mister Schwartz (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201645` | Mithras (G6) | Vampire | No `.gameAction(...)`; declares innate `.bleed(3)`, innate `.strength(2)` + innate minion actions. | No Game Action |
| `201561` | Mkhokheli (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201723` | Monica Giovanni (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201724` | Mora, the Death Seer (G6) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `201028` | Myrna Goldman (G6) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `201784` | M\u00e1ddji, Mistress of Szlachtas (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201765` | Nadezhda (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201031` | Nahum Enosh (G6) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `201562` | Naomi Stewart (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201563` | Nassir (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201606` | Nathan Turner (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201632` | Nathaniel Bordruff (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201607` | Nayarana (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201678` | Neserian (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201564` | Nik Sikko (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201705` | Nikolaus Vermeulen (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201061` | Nitidas (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201608` | Nonu Dis (G6) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `201069` | Nuriel (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201609` | Octane (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201656` | Oluwafunmilayo (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201080` | Omer (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201766` | Onkabetse, Arriviste (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201565` | Oshri Dahan (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201646` | Oskar Anasov (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201767` | Osvaldo K\u00fchnemann (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201726` | Parijat, the Dark Oracle (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201566` | Patrik S\u00f6derberg (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201727` | Peter St. John (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201130` | Porphyry (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201682` | Prentis Derby (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201768` | Przemys\u0142aw, War Beast (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201647` | Queen Anne (G6) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `201660` | Ragnar Nordstrom (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201769` | Rasha Tarabzouni (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201610` | Rayne (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201648` | Regina Blake (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201770` | Rexton "Savage" Abernathy (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201649` | Richard de Worde (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201715` | Rinaldo Albizzi (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201732` | Roger de Camden (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201567` | Rosalina Cortez (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201650` | Rose Abawi (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201651` | Rowena (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201611` | Ruslan Fedorenko (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201568` | Ryan (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201786` | Saankal\u00e1xt (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201658` | Saku Pihlajam\u00e4ki (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201771` | Sakura, The Merciless (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201227` | Salvatore Giovanni (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201233` | Sanjay Chakrabarti (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201253` | Scout Youngwood (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201266` | Serenna the White (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201662` | Sergio Bueno (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201772` | Serhat Gunde, Combat Junkie (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201272` | Shahara al-Rashwa (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201274` | Shalmath (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201612` | Siarhei Levchenko (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201287` | Silas (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201652` | Sri Sansa (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201569` | Sully (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201773` | Surapong (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201688` | Susie Kano (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201774` | Suwira (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201570` | Sybren van Oosten (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201330` | Sylvie Helgon (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201571` | Tamoszius (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201654` | Tegyrius, Vizier (G6) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `201545` | The Dowager (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201641` | The Guardian (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200605` | The Horde (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201411` | The unnamed (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201613` | Theo Bell (G6) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `201728` | Tommaso Sforza (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201572` | Trevon Parker (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201653` | Valerius (G6) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `201614` | Valeriya Zinovieva (G6) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `201433` | Veejay Vinod (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201777` | Verrix, Naughty Boy (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201437` | Vestgeir (G6) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `201453` | Viri (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201615` | Vivian VI (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201776` | V\u011bnceslava, The Implacable (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201594` | Warmaksan (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201573` | Wauneka (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201690` | Whisper (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201471` | Winterlich (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201472` | Wise Frog (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201480` | Xeper, Sultan of Lepers (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201778` | Ximena (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201716` | Yewon Ong (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201779` | Yurena, The Boor (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201780` | Zbigniew, Hunter of Mekhet (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201508` | Zizi (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200021` | \u00c1gi (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201665` | \u00c1ngel Guerrero (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201775` | \u00dcress\u00e9g (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201787` | Addison Payne (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201788` | Aisling Sturbridge (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201789` | Ar\u00edete (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201793` | Carter Vanderweyden (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201795` | Durok (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201797` | Elie Sansaricq (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201801` | Julia Sowinski (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201802` | Kaiser (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201803` | Kali (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201806` | Lu\u00edza (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201807` | Marcela (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201808` | Maria Quit\u00e9ria (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201809` | Mel, a Guerreira Vibrante (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201814` | Rey, o Mentor (G6) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `201817` | Tereza Rossi (G6) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `201818` | Tharmas (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201819` | Thomas Arturo (G6) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201823` | Vritra (G6) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |

</details>


<details>
<summary>Vampires Group 7 — 60 cards (source: StandardCardsVampiresGroup7.java)</summary>

Source: [StandardCardsVampiresGroup7.java](../vtes-engine/src/main/java/net/vekn/vtes/cards/StandardCardsVampiresGroup7.java)

| ID | Card | Type | Notes | Status |
|---|---|---|---|---|
| `201663` | Abaddon (G7) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `200076` | Anarch Convert (ANY) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201666` | Aniel (G7) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201781` | Barachiel (G7) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201625` | Carmelita Neillson (G7) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201668` | Castellan (G7) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201694` | Diana Iadanza (G7) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `201782` | Djeneba (G7) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201670` | Doc Martina (G7) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201671` | Dominica (G7) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201672` | Gathii (G7) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201783` | Hafthor Thorsteinsson (G7) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201697` | Ian Carfax (G7) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201673` | Ilonka (G7) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201674` | Jean-Fran\u00e7ois (G7) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201698` | Juliet Parr (G7) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201699` | Kazuki Hanabira (G7) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201629` | Kevin Jackson (G7) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201675` | Luciano Carvalho (G7) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201700` | Lucinde, Alastor (G7) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `201676` | Malachi (G7) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201702` | Marcos Belegrad (G7) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201703` | Modius (G7) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201704` | Molly MacDonald (G7) | Vampire | No `.gameAction(...)`; declares innate `.strength(2)` + innate minion actions. | No Game Action |
| `201052` | New Blood (ANY) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201785` | Noluthando (G7) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201618` | Okulos (G7) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201679` | Oleg Kaprizov (G7) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201680` | Opikun (G7) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201681` | Phaibun (G7) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201683` | Roberto Rivamonte (G7) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201684` | Roy (G7) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201685` | Sakhar (G7) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201686` | Seraphina (G7) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201706` | Silvian Popescu (G7) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201687` | Sreelekha (G7) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `201689` | Trung Chau Pham (G7) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201707` | Valentina Osako (G7) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201619` | Victoria Ash (G7) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `201691` | Yael (G7) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201692` | Zafira (G7) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201790` | Bruxa Branca (G7) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201792` | Caique (G7) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201791` | Ca\u00e7ador de Raposas (G7) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201794` | Dorinha, a Confusa (G7) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201796` | Eduardo, o Or\u00e1culo Mascarado (G7) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201798` | Gianni D'Angelo (G7) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201799` | Hellene Panhard (G7) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201800` | Hope (G7) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201804` | Katherine Wiese (G7) | Vampire | No `.gameAction(...)`; declares innate `.bleed(2)` + innate minion actions. | No Game Action |
| `201805` | Luana do Lago (G7) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201810` | O Encourado (G7) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201811` | O Grande Arquiteto (G7) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201812` | Padraic Conroy (G7) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201813` | Qadir al-Asmai (G7) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201815` | Samira (G7) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201816` | Sydnelson (G7) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201820` | Torque (G7) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201821` | Tubar\u00e3o (G7) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |
| `201822` | Valerie Duval (G7) | Vampire | Innate minion actions only (`BLEED`, `HUNT`, `RESCUE`, `DIABLERIE`); no `.gameAction(...)`. | No Game Action |

</details>

