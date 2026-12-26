# Tasks

## UI improvements
- [x] Propagate chosen discipline code(s) onto `ClientAction` and `ClientActionEffect` (in addition to `effectLevel`) so dual-discipline cards display exact `[disc] inf/sup` throughout the ongoing action, not only during `CANCEL_WINDOW`
- [x] Table & overlay visual polish (acting minion / target / blocker highlights, clearer cancel-window priority indicator, responsive combat/action overlay layout on smaller viewports)
- [x] Code-split PixiJS and vendor chunks in `vtes-web-client/vite.config.ts` to eliminate the `> 500 kB` Vite bundle warning and improve initial load time
- [x] Game Phase ending buttons could use different colors so player has a easy way to distinguish end each phase.
- [x] During minion phase the main list of possible actions should inform player which minions can perform actions. When player selects minion he gets the standard list as if he clicked the minion card representation.
- [x] During influence phase the main list of possible actions should contain all uncontrolled cards for which there is influence phase game action. When player clicks on the card in question, he gets the standard list of actions as if he clicked on the card representation in the area.
- [x] In UI the button label for voting aginst referendum should say "Vote against"
- [x] When local menu is opened for entity the "Target" option should be more descriptive (based on the game action, "Discard", "Enter combat", "Gain 1 blood", etc.) based on the current game action.


## Game Engine
- [x] Populate crypt card trait markers (`blackHand`, `seraph`, `infernal`, `redList`, `sterile`) across `StandardCardsVampires*.java` so the 70+ trait-gated library cards work on standard vampires (see [requirements_roadmap.md](requirements_roadmap.md))
- [x] Implement Burn Option unlock-phase mechanics (51 cards, including trait-gated Masters) and *"usable by a vampire being burned"* reactions (`Ashes to Ashes`, `Orgy of Blood`, `Consume the Dead`, `Ritual of the Bitter Rose`)
- [x] Implement Imbued Conviction play-time cost deduction (unlocks `Power` and `Conviction` library cards)
- [x] Refactor & cleanup per [cleanup-and-refactoring-plan.md](cleanup-and-refactoring-plan.md): decompose `View.java` (`AttributeEffectPipeline`, `GameActionAssigner`), clean up `PlayerView` & enum/attribute naming (`Title`, `Clan`, `Attributes.ROUND`), and trim dead stubs (`CardBuilder.with*`, `.window(...)`)
- [x] `Go Anarch` action costs only 1 blood if controller controls anarch vampire
- [x] Torque special text, that allows titled vampire to enter combat with him should not work for other vampires of Torque's controller
- [x] Kyoko Shinsegawa doesn't have standard hunt action
- [x] Anarch troublemaker should be locked when the controller changes (it should be locked at the moment of using it)
- [x] When player discards card in Game Log it says Discard Card: hand card. At this point it should really display card name.
- [x] Checked Organized resistance, it must force to block, not just give possibility to block.
- [x] When blocking player gets impulse and the stealth > intercept, he must either add intercept or decline block. Passing impulse here doesn't make sense.
- [x] When acting player gets impulse and stealth <= intercept, he must either add stealth or declare action blocked. Passing impulse here doesn't make sense.
- [x] When vampire with "Fame" is in torpor, each methuselah burns 1 pool during his unlock phase
- [x] Cloak of Gathering superior is placed as reaction in action overlay, not as a modifer.
- [x] When strike with "Weighted Walking Stick" is resolved (even if prevented) number of counters removed from stick is the amount of damage (this sticks +1 also counts toward the number of removed counters)
- [x] When a vampire uses meneuver to change range, he cannot immediately use another meneuver to change range again. Unless opposing minion uses his menuver no more menuvers are allowed by either player. 
- [x] The same applies to press step. If minion uses press, he must wait for opposing minion to use his press before using another.
- [x] When card granting maneuver is used in determine range step. The range is changed immediately no need to wait. If you gain maneuver any other way it is stored for future use.
- [x] When card granting press is used in press step. The continuation of combat is changed immediately no need to wait. If you gain press any other way it is stored for future use.
- [ ] Go through crypt cards and each vampire action, they are not using much of card requirements and so there is a lot of duplication

## Card Pool
- [x] Finish remaining near-100% library categories (18 cards total): `Reaction` (7 stubs), `Combat` (5 stubs), `Combat/Reaction` (4 stubs), `Action/Reaction` (1 stub), `Action/Combat` (1 stub)
- [x] Finish remaining `Retainer` (15 stubs), `Action Modifier/Combat` (9 stubs), and `Action Modifier/Reaction` (15 stubs) cards
- [ ] Complete near-ready classic precon sets to 100%: `KSU` (1 left), `SP` (6 left), `BH` (8 left), `LoB` (8 left), `CE` (11 left), `Third` (15 left), `SW` (15 left), `KoT` (16 left)
- [ ] Implement remaining library waves: `Action` (193 stubs), `Event` (40 stubs), `Power` (14 stubs) (`Action Modifier` 270/270, `Reaction` 156/156, `Combat` 379/379, `Equipment` 166/166, `Master` 536/536, `Ally` 125/125, `Retainer` 54/54, `Conviction` 3/3 complete)
- [ ] Implement remaining crypt special abilities across Groups 2–4 + Imbued (**Groups 1, 5, 6, and 7 are 100% complete**; 556 remaining across Groups 2–4 + Imbued — Waves 9A–9F completed all 113 Group 5 special-text vampires)

## Cards
- [ ] Spying Mission is playeable for stealth even when stealth is not needed
- [ ] Implement `Aabbt Kindred` (`200001`) directed-action prohibition (*"Aabbt Kindred cannot perform directed actions unless Nefertiti is ready"*) in [CryptCardsAaToAl.java](../vtes-engine/src/main/java/net/vekn/vtes/cards/crypt/CryptCardsAaToAl.java) and migrate the 57 existing test files using `"200001"` as a generic dummy vampire fixture to a vanilla fixture (e.g. `"200002"` Aaron Bathurst) in batches of ≤ 10 files
- [x] Verify `Heart of Nizchetus` (`100903`) behavior in [StandardCardsEquipment.java](../vtes-engine/src/main/java/net/vekn/vtes/cards/StandardCardsEquipment.java): enforced atomic completion (`GameView.newGameAction` blocks any non-`100903:bottom` action while `HEART_OF_NIZCHETUS_PENDING_BOTTOM > 0`, `maybeOpenPendingDiscardDown` skips discard-down during resolution, and `handProviderUsable()` guards the equip action) with regression coverage in `DrawReplacementPipelineTest`

## Operations & Deployment
- [ ] Verify partial-rebuild `Build & Deploy` workflow ([deploy.yml](../.github/workflows/deploy.yml)) in production (e.g. `build_backend` + `build_web_client` only) and confirm `Caddyfile` reload + live `inf`/`sup` mode badges and Rumor Mill fix
- [ ] Run live production playtest with scenario mode enabled and log any rules or UX issues here



