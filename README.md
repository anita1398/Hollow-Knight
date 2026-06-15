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

Cheats use `Ctrl` with `B`, `N`, `H`, `S`, or `G`.

Save files are stored as JSON in the local `saves` directory.
Each save keeps player statistics, boss state, settings, charms, achievements,
and NPC progress.
