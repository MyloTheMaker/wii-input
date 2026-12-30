# Padventure

A 2.5D platformer for one to four players, with nearly any controller you own. It runs on Minecraft 1.21.1 with Fabric and Fabric API, and takes Minecraft's own game out of the way: it starts by itself, and there are no worlds or servers to open. Use it in an instance of its own.

The only other thing that's playable next to it is [Encore Edition](https://github.com/MyloTheMaker/Rhythm-Mod). With both installed there's a button for it in the main menu; its servers and the "Realms" button are closed off here.

## Controllers

| Controller | How it's read | Good to know |
|---|---|---|
| Wii Remote, alone or with Nunchuk, Classic Controller, guitar, drums, Taiko drum | directly | *Controllers > Pair a Wii Remote*, then press the red SYNC button. Shake to spin |
| Wii U Pro Controller | directly | pairs the same way |
| Joy-Cons, Switch Pro, Switch Online SNES, N64 and Mega Drive | directly | pair in the system's Bluetooth settings. Joy-Cons work one each (sideways) or as a pair |
| GameCube controllers and DK Bongos | directly, through Nintendo's adapter in Wii U mode | on Windows the adapter's usual driver may be in the way (Dolphin's guide replaces it). In "PC" mode an adapter is an ordinary controller |
| PlayStation 3 | directly on Windows, on a cable | Windows may need a driver. Linux knows it by itself |
| PlayStation 4 and 5, Xbox | by the system | just plug in or pair |
| Steam Controller | directly on Windows, when Steam is closed | Linux knows it by itself |
| NES, SNES, N64, Mega Drive, Saturn, Dreamcast, PS1, PS2, dance mats and so on, on a USB adapter | by the system | if the buttons are mixed up: *Controllers > Set up all*. Worn sticks that don't reach the edge any more are stretched by themselves |

Not supported: the Wii U GamePad and Switch 2 controllers on a cable. On a Mac only controllers the system knows by itself work.

**Linux:** programs may not read controllers directly until you allow it. Put this in `/etc/udev/rules.d/70-padventure.rules`, then plug the controller in again:

```
KERNEL=="hidraw*", ATTRS{idVendor}=="057e", TAG+="uaccess"
KERNEL=="hidraw*", KERNELS=="*:057E:*", TAG+="uaccess"
```

## Moves

| | |
|---|---|
| Jump | hold for higher. Three in a row while running: the third is the highest. Against a wall: wall jump |
| Run | hold it. Also uses your power, and picks things up (let go to throw) |
| Spin | knocks things over; in the air it holds you up for a moment |
| Down | crouch. While running or on a slope: roll. In the air: ground pound |
| Down, then Spin a few times | spin dash |
| Up | doors, vines, talking |

Keyboard: WASD or arrows, Space jumps, left Shift runs, C spins, V is the spare item, P pauses. A second player can use the right side: arrows, right Shift, `/` and `.`.

## Making your own

*My adventures > New.* An adventure has levels, overworlds and scenes, and is one file in `config/padventure/adventures`.

- **Tab** switches between 2D and 3D. Everything works the same in both.
- **[** and **]** switch layers, **1** to **6** the tools, **P** plays from the start and **H** from the mouse.
- Pipes and doors: pick one, press *Link to*, click the other one. It can be on another layer or in another area.
- Rolling hills, rails, platforms and saws follow points: drag them.
- The *Minecraft* tab has every full block Minecraft has.
- Badge houses, coin rushes and medal shops can go on your own maps too.
- With a controller: the stick moves, and the buttons are listed along the bottom.

## Levels and mods from New Super Mario Bros. Wii

*My adventures > Import Wii levels and mods*, or drop files on the window: the whole game as Dolphin takes it apart (*Properties > Filesystem > Extract Entire Disc*), a whole mod as a folder or `.zip` (Riivolution layout, the kind with `Stage`, `Object` and `Sound` folders or an XML file), or single `.arc` levels.

**Bring your own copy's files once.** A mod only holds what it changes. For everything else (many enemies, backgrounds and tilesets), take the files out of your own copy with Dolphin (*Properties > Filesystem > Extract Entire Disc*) and drop that folder too. Padventure remembers where it is for the next mod. Without it, whatever is missing looks like Padventure's own. No files from the game are in this mod, and none are ever uploaded.

What comes across: the tilesets' pictures (moving ones too), backgrounds, models and their movements, music with its loop points, level names, and world maps made with Koopatlas. Levels keep their rooms, pipes, doors, zones, events and switches, rotating and moving pieces, platforms, enemies, items, red rings, star coins (as medals) and both kinds of flag.

What doesn't: a mod's own program code. New enemies, bosses and menus that a mod programmed itself turn into what's most like them here. Bosses always fight like Padventure's, but look like the original's when their models are there. The original game's own world maps aren't read, so its levels get a simple map.

**Mario's looks.** *Options > Mario's looks* has separate switches. For Padventure's own story: *Mario levels* (blocks, pipes, enemies, items and backgrounds) and *Mario players*. For imported levels: *Mario players*, on unless you'd rather play them as Padventure's own people. You also pick who the first player is: Mario, Luigi or a Toad. It all comes from what you imported; nothing of it is in this mod. Which picture belongs where is learned from the imported levels, so it works with any mod's blocks. What an import has no model of keeps Padventure's look, and so do the story's bosses. The levels themselves stay the same.

**Moving like the original.** In imported levels Mario runs, jumps, slides, swims and wall jumps by the original's rules, and walking enemies and shells go by its speeds. The exact numbers are read out of your own game's program: `sys/main.dol`, and `files/rels/d_enemiesNP.rel.LZ` for some enemies. Without those files close estimates are used. *Options > Mario's own moves* turns it off. It reads numbers, it doesn't run the game's program: that takes a whole emulator. So bosses and the more complicated enemies still think like Padventure's own, and new code in a mod does nothing here.

An imported adventure can be opened in the editor, with its own pictures in 2D. Its maps can be played, not changed. The pictures and sounds are kept in a `.pack` file next to the adventure, which can be a few hundred MB.

## For working on it

The game (`game`), what it looks like (`view`), the Wii's file formats (`wii`) and the controllers (`pad`) don't know about Minecraft, so they can be run without it:

- `./gradlew levelTests` finishes every level of the story with an automatic player. `Make medals` does the same for every medal.
- `./gradlew padTests` checks the controller readers against made-up controllers.
- `Look <folder>` walks through the menus and saves pictures.
- `./gradlew wiiTests` builds a small mod in the Wii's formats from nothing and reads it back.
- `./gradlew toyTests` puts every enemy, item and gadget, in every kind, into a level and runs around in it.
- The story's levels are written in `Demo.java` and `Lands.java` in `src/test/java/dev/padventure/tools`, its maps and scenes in `Story.java`; `Make write` turns them into `unplugged.json`, and `Make attract` records the runs behind the main menu.
- `tools/make_art.py` and `tools/make_sounds.py` draw and synthesize everything you see and hear. Nothing is taken from other games.

Not an official Minecraft product. Not approved by or associated with Mojang, Microsoft, Nintendo, Sony or Valve.
