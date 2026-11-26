# java-text-adventure-01

OCTAD = **O**pen **C**ollege **T**ext **AD**venture

A simple, text-only Java version of the **OCTAD Team 2** Unity C# text adventure
([Year4-Games-Development/OCTAD-team-2](https://github.com/Year4-Games-Development/OCTAD-team-2), 2018). Same planet, same locations and the same texts,
but it runs in the terminal with plain Java - no libraries, no build tool.

## The game

Your ship has crash-landed on an alien planet. Your oxygen drops by 2% every turn
you spend outside the ship (it refills when you go back inside). An oxygen tank in
the cave tops you up by 20%.

To escape: find the old man's hat, give it back to him in the tavern, and take his
reward (a part for your ship) back to the ship.

## Run it

Run these from the project folder (the one containing `src` and `data`):

```bash
javac -d out src/*.java
```

```bash
java -cp out Main
```

## Two games, one engine

`java -cp out Main` shows a menu of every `.json` game in the `data` folder:

| Game | File |
|---|---|
| **Stranded** (the original OCTAD Team 2 game) - crash-landed on an alien planet, help the old man in the tavern and escape | `data/game.json` |
| **The Sunken Galleon** - dive to an old wreck, help the old diver in the sea cave and bring the captain's Gold Compass back to your boat | `data/sunken-galleon.json` |

Both use exactly the same Java code - only the JSON file is different.

To make your own game, copy one of the JSON files into `data`, change it, and it appears in the menu
(its `title` is the menu text). A file with a mistake is reported and left out of the menu.
To skip the menu and play one file directly: `java -cp out Main data/my-game.json`

## The game data - `data/game.json`

All the game content lives in `data/game.json`, not in the Java code, so you can change
the story, add locations or items, without touching Java (and without recompiling).

- **settings**: `title`, `startLocation`, `oxygen` (`max`, `usedPerTurn`, `refillLocation`),
  `win` (`location`, `itemNeeded`, `text`), `gameOverText`
- **`locations`**: a list - each has a `name`, `exits` (e.g. `{ "south": "Cave" }`),
  `descriptions`, `look` and `help` (lists of texts), and optionally:
  - `talk` - what someone here says
  - `items` - `{ "name", "description" }`, plus `"oxygenBoost": 20` for an item that is used at once
  - `quest` - `name`, `description`, `itemNeeded`, the `reward` item, and the texts the character says

Exits and settings refer to locations by their `name`. If something is wrong in the file the
game says what and where, e.g. `there is no location called "Caves"` or `JSON error on line 29`.

Java has no built-in JSON reader, so `JsonReader.java` is a small one (~200 lines) written for
this project: JSON objects become `HashMap`s, lists become `ArrayList`s.

## Commands

| Command | Short form | What it does |
|---|---|---|
| `north` `south` `east` `west` | `n` `s` `e` `w` | move |
| `look` | `l` | look around (look again to notice something else) |
| `talk` | | talk to anyone here (may give you a quest) |
| `pick up` / `pick up <item>` | `pickup`, `take`, `get` | pick up an item (any word of its name works, e.g. `pick up tank`) |
| `give <item>` | | give an item to someone here |
| `backpack` | `i` | show your items |
| `journal` | `j` | show your quests |
| `oxygen` | `o2` | show your oxygen level |
| `help` / `help <command>` | `?` | list commands, plus a tip for this location |
| `quit` | `q` | quit |

## The classes

| Unity C# (OCTAD-team-2) | Java | Notes |
|---|---|---|
| - | `Main` | start menu - lists the games in `data/` and loads the one chosen |
| `MyGameManager` + `UserInputter` | `Game` | `Scanner` input loop + one method per command |
| `CommandParser` + `CommandAndOtherWords` + `Util` enums | `CommandParser` + `Command` | verbs are plain Strings, synonyms mapped to one verb |
| `Map` | `GameMap` | loads `data/game.json`, builds the locations (2 passes: create, then link exits) |
| - | `JsonReader` | small JSON reader, so no libraries are needed |
| `Location` | `Location` | exits, descriptions, look/help texts, items, quest |
| `Player` | `Player` | location, oxygen (int %), backpack, quests |
| `PickUp` | `Item` | `oxygenBoost` (from the JSON) replaces the hard-coded id check |
| `Quest` | `Quest` | adds the item needed, reward item and character texts, so the quest can be finished |

Differences from the Unity original:
- the game data is loaded from a JSON file (the Unity team's `Util.cs` had `// TODO: Read a file instead.`)
- finished the hat quest (`give hat`) and added a win (repair the ship) and lose (oxygen runs out)
- fixed bugs: `backpack`/`journal` only listed the last entry, LOOK and HELP shared one counter,
  and the Scrapyard's look texts were overwritten by its help texts
- the Cave's "lantern" look text now hints at the oxygen tank instead (there is no lantern item)

## Licence

MIT - see [LICENSE](LICENSE). Based on the MIT-licensed
[OCTAD Team 2](https://github.com/Year4-Games-Development/OCTAD-team-2) Unity game
by Year4-Games-Development.
