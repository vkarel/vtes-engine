# Tasks 

## Game Engine
- [x] add a influence game action for sabbat vampires to burn blood and choose path
- [x] add trigger? to remove title that belongs to sect the vampire do not belongs to
- [x] add correct trigger for player being ousted
  - [x] recognize that player lost all pool and handle posting the oust event
  - [x] award ousted player predator with VP
  - [x] recognize that there is only one player left and award him VP, then resolve the game
  - [x] ousted player is removed from the game, all cards that are controlled by him are removed from the game (except those that are controlled by other players)

## i18n
[ ] update the list of message keys

## UI
- [ ] display sect counters on vampire
- [ ] display clan counters on vampire
- [ ] display path counter on vampire
- [ ] in vampire details have the explanations for effect like +1 bleed, +1 strength, etc. (on hover) 
- [ ] have a better more informative way to display cards played during an action and their effect on the action
  - [ ] display modifiers to the action
  - [ ] display temporary effects on the action
  - [ ] display other things that can affect the outcome of the action  
  - [ ] display the action type (bleed, bunt, political, etc.)
- [ ] have a panel (above game log) with active players + their pools + edge controller + VPs
- [ ] improve game log tree view with all cards played/user during the action
- [ ] improve game log with blocking status (declared/declined/etc.)
- [ ] during voting replace "for" with "in favor" and "against" with "opposed"
- [ ] during voting have the current result (passing by X, failing by X, draw) display in the view
- [ ] during voting add third column for "abstain"
- [ ] during voting add information whether the vampires votes were forced (e.g. telepatic vote counting, etc.). on hover show tooltip with explanation, what card/effect forced the vote

## Combat UI
- [ ] explicit UI display for combat (similar to referendum detailed view)
- [ ] have acting minion on the left, defending minion on the right
- [ ] under the card image have list of effects usable by that minion and not yet used
- [ ] these action become highligted when they can be used (and use them on click event)
- [ ] in center have combat log (strikes + damage, environmental damage, distance change, presses, etc.)