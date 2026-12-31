# About
**Mocap Plus** is a Minecraft mod that allows you to record and replay player movements. It is created mainly for people who want to create complex scenes in Minecraft without using real players.

It records:
- movements
- sprinting, jumping, swimming, sneaking
- swinging hands
- using items
- items in hands and armor
- states like being on fire, being invisible, or glowing
- placing, breaking and interacting with blocks
- flowing water, redstone and falling sand
- nearby entities and riding them
- chest contents and sign text
- explosions
- voice chat (with Simple Voice Chat)
- emotes and animations (with Emotecraft, Essential or playerAnimator)
- cosmetics, avatars and player models (with Essential, Figura or Customizable Player Models)
- worn accessories (with Curios, Trinkets or Accessories)
- attacks, rolls, elytra rolls and parkour moves (with Better Combat, Combat Roll, Do a Barrel Roll or ParCool!)
- guns and spells (with TaCZ, Superb Warfare, Iron's Spells or Spell Engine)
- morphs and sizes (with Woodwalkers or Pehkui)
- playing instruments (with Immersive Melodies)
- Pokemon (with Cobblemon)
- carried blocks and mobs, and backpacks (with Carry On or Traveler's Backpack)
- trains, contraptions and ships (with Create, Sable or Valkyrien Skies)
- VR players with their head and hands (with Vivecraft or Visor)

After you save recording, you can create a scene, to which you can add multiple recordings or other scenes, with parameters like player name, position offset, or start delay.

Fork of [Motion Capture](https://modrinth.com/mod/motion-capture) by mt1006.

# How to use
Press `K` to open the menu, or use commands:

```
/mocap record <name> - Start recording
/mocap stop - Stop and save
/mocap play <name> - Play it
```

To play multiple recordings at once, add them to a scene:

```
/mocap scenes add_to <scene> <recording> [delay] [player_name] [skin_source] [skin]
/mocap play <scene>
```

You can also add scenes to other scenes, by putting a dot before the scene name.

Other useful commands:

```
/mocap recording start <players> - Record other players
/mocap recording start_with <name> - Record while playing something
/mocap recordings trim <name> <start> <end> - Cut a recording
/mocap playback start_at <name> <x> <y> <z> - Play it somewhere else
/mocap playback preview <name> - Show where actors start
/mocap playback pov start - Watch as one of the actors
/mocap playback modifiers set time speed <speed>
/mocap settings [...]
/mocap help
```

Recordings from the original mod still work.

# Other mods
Mocap Plus also supports the following mods, most of them via built-in [addons](https://github.com/vowless-dev/mc-mocap-mod/wiki/Addons).

| Mod | What gets recorded |
|---|---|
| [Accessories](https://modrinth.com/mod/accessories), [Curios](https://modrinth.com/mod/curios), [Trinkets Updated](https://modrinth.com/mod/trinkets-updated) | Items in their slots, also cosmetic and hidden ones |
| [Better Combat](https://modrinth.com/mod/better-combat) | Attacks with their animations, also with two weapons |
| [Carry On](https://modrinth.com/mod/carry-on) | Carried blocks and mobs |
| [Cobblemon](https://modrinth.com/mod/cobblemon) | Pokemon, also sent out ones (add `cobblemon:pokemon` to `track_entities`) |
| [Combat Roll](https://modrinth.com/mod/combat-roll) | Rolls |
| [Create](https://modrinth.com/mod/create), [Create Fly](https://modrinth.com/mod/create-fly) | Trains and players on them, seats, other contraptions |
| [Customizable Player Models](https://modrinth.com/plugin/custom-player-models) | Models and gestures |
| [Do a Barrel Roll](https://modrinth.com/mod/do-a-barrel-roll) | Rolls while flying with an elytra |
| [Emotecraft](https://modrinth.com/plugin/emotecraft) | Emotes |
| [Essential](https://modrinth.com/mod/essential) | Cosmetics and emotes |
| [Figura](https://modrinth.com/mod/figura) | Avatars and pings |
| [Immersive Melodies](https://modrinth.com/mod/immersive-melodies) | Playing instruments, from the same point of the song |
| [Iron's Spells 'n Spellbooks](https://modrinth.com/mod/irons-spells-n-spellbooks) | Spells, also charged and continuous ones |
| [ParCool!](https://modrinth.com/mod/parcool) | Wall runs, rolls, hanging on edges and other moves |
| [Pehkui](https://modrinth.com/mod/pehkui), [Pehkui Rebuilt](https://modrinth.com/mod/pehkui-rebuilt) | Sizes of players and mobs |
| [playerAnimator](https://modrinth.com/mod/playeranimator) | Animations of other mods that use it (needs Mocap Plus and playerAnimator on the clients) |
| [Sable](https://modrinth.com/mod/sable), [Valkyrien Skies](https://modrinth.com/mod/valkyrien-skies) | Moving structures and ships with the actors on them |
| [Simple Hats](https://modrinth.com/mod/simple-hats) | Hats, worn on the head or in accessory slots |
| [Simple Voice Chat](https://modrinth.com/plugin/simple-voice-chat) | Voice chat, played from the actors |
| [Sophisticated Backpacks](https://modrinth.com/mod/sophisticated-backpacks) | Backpacks, worn on the chest or in accessory slots |
| [Spell Engine](https://modrinth.com/mod/spell-engine) | Spells, cast again by the actors |
| [Superb Warfare](https://modrinth.com/mod/superb-warfare) | Shots, actors fire real bullets |
| [TaCZ](https://modrinth.com/mod/timeless-and-classics-zero) | Aiming, shooting and reloading guns |
| [Traveler's Backpack](https://modrinth.com/mod/travelersbackpack) | Backpacks |
| [Visor](https://modrinth.com/mod/visor) | VR players: head, hands, body trackers and fingers |
| [Vivecraft](https://modrinth.com/mod/vivecraft) | VR players: head, hands and body trackers |
| [Woodwalkers](https://modrinth.com/mod/woodwalkers), [Remorphed](https://modrinth.com/mod/remorphed) | Morphs |

Settings for them are in `/mocap settings addons`.

# Example

Simple example of one recording used 4 times in a scene with time and position offset

![recording used 4 times in a scene with time and position offset](https://raw.githubusercontent.com/vowless-dev/mc-mocap-mod/_common/screenshots/example1.png)

One recording of climbing stairs used multiple times in a scene with start delay

![recording of climbing stairs used multiple times in a scene with start delay](https://raw.githubusercontent.com/vowless-dev/mc-mocap-mod/_common/screenshots/example2.png)

# Building
All versions are built from this branch with [Stonecutter](https://stonecutter.kikugie.dev/). Code that differs between versions is marked with comments like `//? if >=1.21.11 {`.

```
gradlew :26.4-fabric:build      one version
gradlew build                   all of them
```

Support for other mods is in `addons/<mod>`, each built the same way. After building them, `python addons/collect.py` copies their jars to `addons/jars`, where the Mocap Plus build picks them up.
