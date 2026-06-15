# Project Report

## Architecture

The implementation follows MVC:

- `model/GameModel.java`: world state, physics, combat, enemies, boss, charms,
  achievements and gameplay rules.
- `view/GameView.java`: Java2D rendering and menu layout only.
- `controller/GameController.java`: keyboard/mouse input and game loop.
- `persistence/SaveManager.java`: JSON save and load.

## Implemented assignment features

- Main, start, settings, guide, achievements, pause and inventory menus
- Four save slots using JSON files
- Persistent charms, achievements, settings, boss state and NPC progress
- Two visually distinct connected environments
- Platforms, spikes, safe-position respawn and smooth camera
- Run, variable jump, double jump, dash, pogo and directional attacks
- Masks, soul vessel, focus healing and temporary invincibility
- Four enemy AI types: ground patrol, flying pursuit, charging enemy and laser enemy
- Accurate Mosquito locked charge, Hornhead rest cycle and Guardian enrage behavior
- False Knight arena, health bar, phase two, stun and five attack choices
- Vengeful Spirit and Howling Wraiths spells
- Zote NPC with interaction prompt, sequential dialogue and later precepts
- Five charms with three charm notches
- Five achievements and achievement notifications
- Required cheat codes
- Event-based sound effects and smooth area-music transitions
- End screen with deaths, kills and elapsed time

## Notes

The project intentionally has no external dependencies or binary assets. It
can be compiled and reviewed on any system with a standard Java Development
Kit.
