# Hollow Knight - Advanced Programming Project

A dependency-free Java2D implementation of the fourth Advanced Programming
assignment. The project uses the Model-View-Controller architecture and runs
with a standard JDK.

## Run

On Windows:

```text
run.bat
```

Or manually:

```text
javac -encoding UTF-8 -d out src/ir/sharif/hollowknight/Main.java src/ir/sharif/hollowknight/model/GameModel.java src/ir/sharif/hollowknight/view/GameView.java src/ir/sharif/hollowknight/controller/GameController.java src/ir/sharif/hollowknight/audio/AudioManager.java src/ir/sharif/hollowknight/persistence/SaveManager.java
java -cp out ir.sharif.hollowknight.Main
```

## Controls

- Arrow keys: move and aim
- `Z` or `Space`: jump and double jump
- `X`: nail attack
- `C`: dash
- `V`: Vengeful Spirit
- `Up + V`: Howling Wraiths
- Hold `A`: focus and heal
- `E`: interact with Zote
- `I`: inventory
- `Esc`: pause

The pause menu includes `SAVE & MAIN MENU` and `SAVE & QUIT GAME`. Both save
the current slot before leaving.

## Cheat Codes

Cheat codes work during gameplay:

- `Ctrl + B` - Boss Arena Teleport: moves the Knight directly to the
  entrance of the False Knight arena.
- `Ctrl + N` - Noclip / Spectator Mode: toggles fast free movement without
  gravity or collision. Use the arrow keys and jump/down keys to fly.
- `Ctrl + H` - Emergency Heal: immediately restores all health masks.
- `Ctrl + S` - Refill Soul Vessel: immediately fills the soul vessel to 99.
- `Ctrl + G` - God Mode: toggles complete immunity to enemies, projectiles,
  spikes, and boss attacks.

Save files are stored as JSON in the local `saves` directory.
Each save keeps player statistics, boss state, settings, charms, achievements,
and NPC progress.
