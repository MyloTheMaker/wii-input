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

## Levels from New Super Mario Bros. Wii

*My adventures > Import Wii levels*, or drop files on the window. It reads `.arc` levels (also `.arc.LZ`) from your own copy of the game, taken out with Dolphin, and ones made with level editors. Bring the `Texture` folder that sits next to the levels: it holds the shape of the ground. Without it the ground is a guess.

What comes across: ground, slopes, blocks and what's in them, coins, water and lava, most enemies, moving platforms, red rings, star coins (as medals), rooms, pipes, doors, checkpoints and both kinds of flag. What doesn't: anything run by events or rotation, tilting platforms, and the front layer that hides secret rooms. Pictures, music and sounds aren't read. Bosses become the ones from here.

## For working on it

The game (`game`), what it looks like (`view`) and the controllers (`pad`) don't know about Minecraft, so they can be run without it:

- `./gradlew levelTests` finishes every level of the story with an automatic player. `Make medals` does the same for every medal.
- `./gradlew padTests` checks the controller readers against made-up controllers.
- `Look <folder>` walks through the menus and saves pictures.
- `./gradlew wiiTests` builds a small level in the Wii format from nothing and reads it back.
- The story's levels are written in `Demo.java` and `Lands.java` in `src/test/java/dev/padventure/tools`, its maps and scenes in `Story.java`; `Make write` turns them into `unplugged.json`, and `Make attract` records the runs behind the main menu.
- `tools/make_art.py` and `tools/make_sounds.py` draw and synthesize everything you see and hear. Nothing is taken from other games.

Not an official Minecraft product. Not approved by or associated with Mojang, Microsoft, Nintendo, Sony or Valve.
