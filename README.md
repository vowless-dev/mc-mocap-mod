# About
**Motion Capture** is a Minecraft mod that allows you to record and replay player movements. It is created mainly for people who want to create complex scenes in Minecraft without using real players.

It records:
- movements
- sprinting, jumping, swimming, sneaking
- swinging hands
- using items
- items in hands and armor
- states like being on fire, being invisible, or glowing
- placing, breaking and interacting with blocks
- nearby entities and riding them

After you save recording, you can create a scene, to which you can add multiple recordings or other scenes, with parameters like player name, position offset, or start delay.

CurseForge page: https://www.curseforge.com/minecraft/mc-mods/motion-capture-mod-mocap

Modrinth page: https://modrinth.com/mod/motion-capture

# How to use

### With GUI

Press `M` (it can be changed in controls) to open the GUI. You need to have permission to use commands, so in singleplayer cheats have to be enabled.

- **Record** - start and stop recording, then save it.
- **Recordings** - play, preview, trim, rename or delete recordings and add them to scenes.
- **Scenes** - play scenes and change player name, delay and speed of their elements.
- **Playing** - pause or stop playbacks or watch them from actor's point of view.
- **Settings** - all settings, with descriptions displayed after hovering over their names.

### With commands

- First, you need to start recording using ```/mocap recording start```. It will record all your movements or movements of a player given as an argument.
- Then, you can stop recording using ```/mocap recording stop``` and save it with ```/mocap recording save <name>```.
- Use ```/mocap playback start <name>``` to play recording.
- You can also create scenes to which you can add multiple recordings or other scenes, with parameters like player name, position offset, or start delay.
- To create scene use ```/mocap scenes add <scene_name>```. Then, add your recording using ```/mocap scenes add_to <scene_name> <recording_name> [delay] [player_name] [skin_source] [skin]``` (you can skip arguments in square brackets if you want).
- To play scene use ```/mocap playback start .<scene_name>``` - you need to put a dot before the scene name.
- By putting a dot before name, when using ```/mocap scenes add_to (...)```, you can also add scenes to other scenes.

### Useful commands and settings
```
/mocap recording start_with <name> - Starts recording and playback at the same time
/mocap recordings trim <name> <new_name> <start> [end] - Saves part of a recording, e.g. from 1.5s to 10s
/mocap playback start_at <name> <x> <y> <z> - Plays it somewhere else, use ~ ~ ~ for your position
/mocap playback preview <name> - Shows where actors will start
/mocap playback pov start <id> [actor] - Shows playback from actor's point of view
/mocap playback modifiers set time speed <speed> - Changes speed of playbacks started by you
/mocap settings playback invulnerable_playback false - Allows actors to be hit
/mocap settings playback knockback true - Allows actors to receive knockback when they are hit
/mocap settings playback drop_items_on_death true - Makes killed actors drop their items
/mocap settings playback actor_health 40 - Gives actors 20 hearts
/mocap settings playback hit_range 1 - Allows actors to hit players and mobs
/mocap settings playback deduplicate_entities true - Shows mobs recorded in multiple recordings of a scene only once
/mocap settings recording track_entities * - Records all mobs and other entities
```

### Commands
```
/mocap recording [...] - Recording player movements
/mocap recordings [...] - Managing recording files
/mocap scenes [...] - Creating and modifying scenes
/mocap playback [...] - Playing scenes and recordings
/mocap settings [...] - Shows and modifies settings
/mocap misc [...] - Synchronization, cache and extensions
/mocap info - Displays information about mod
/mocap help - Displays help message
```

# Example

Simple example of one recording used 4 times in a scene with time and position offset

![](https://raw.githubusercontent.com/mt1006/mc-mocap-mod/_common/screenshots/example1.png)

One recording of climbing stairs used multiple times in a scene with start delay

![](https://raw.githubusercontent.com/mt1006/mc-mocap-mod/_common/screenshots/example2.png)
