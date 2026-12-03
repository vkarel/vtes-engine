# Tasks 

## Game Engine
- [x] add a influence game action for sabbat vampires to burn blood and choose path
- [x] add trigger? to remove title that belongs to sect the vampire do not belongs to
- [x] add correct trigger for player being ousted
  - [x] recognize that player lost all pool and handle posting the oust event
  - [x] award ousted player predator with VP
  - [x] recognize that there is only one player left and award him VP, then resolve the game
  - [x] ousted player is removed from the game, all cards that are controlled by him are removed from the game (except those that are controlled by other players)
- [ ] when action is declared blocked then the state is switched to blocked, acting minions controller remains on impulse (still can play modifier). after that impulse goes to the blocking minions controller (but no stop blocking)
- [ ] Torque can use add additional strike since the beggining of combat but it should be after initial strike resolution
- [ ] with additional strikes can strike be chosen 

## i18n
- [x] update the list of message keys

## UI
- [x] display sect counters on vampire
- [x] display clan counters on vampire
- [x] display path counter on vampire
- [x] in vampire details have the explanations for effect like +1 bleed, +1 strength, etc. (on hover) 
- [x] have a better more informative way to display cards played during an action and their effect on the action
  - [x] display modifiers to the action
  - [x] display temporary effects on the action
  - [x] display other things that can affect the outcome of the action  
  - [x] display the action type (bleed, bunt, political, etc.)
- [x] have a panel (above game log) with active players + their pools + edge controller + VPs
- [x] improve game log tree view with all cards played/user during the action
- [x] improve game log with blocking status (declared/declined/etc.)
- [x] during voting replace "for" with "in favor" and "against" with "opposed"
- [x] during voting have the current result (passing by X, failing by X, draw) display in the view
- [x] during voting add third column for "abstain"
- [x] during voting add information whether the vampires votes were forced (e.g. telepatic vote counting, etc.). on hover show tooltip with explanation, what card/effect forced the vote

## Combat UI
- [x] explicit UI display for combat (similar to referendum detailed view)
- [x] have acting minion on the left, defending minion on the right
- [x] under the card image have list of effects usable by that minion and not yet used
- [x] these action become highligted when they can be used (and use them on click event)
- [x] in center have combat log (strikes + damage, environmental damage, distance change, presses, etc.)

## 2-Player Format Card Pool
- [x] implement and unit test all First Blood starter deck cards (`109` cards: `30` crypt + `79` library)
- [x] implement and unit test all VEKN 2-Player Format library cards (`198` cards across Masters, Actions, Political Actions, Action Modifiers, Reactions, Combat, Equipment, Retainers, and Allies)
- [x] implement and unit test all VEKN 2-Player Format crypt vampires (`113` vampires across Groups 5, 6, 7, and ANY)