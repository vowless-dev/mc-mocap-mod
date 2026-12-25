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
- explosions
- voices (with [Simple Voice Chat](https://modrinth.com/plugin/simple-voice-chat))

After you save recording, you can create a scene, to which you can add multiple recordings or other scenes, with parameters like player name, position offset, or start delay.

CurseForge page: https://www.curseforge.com/minecraft/mc-mods/motion-capture-mod-mocap

Modrinth page: https://modrinth.com/mod/motion-capture

# How to use

### With GUI

Press `K` (it can be changed in the "Motion Capture" section of Options > Controls > Key Binds) to open the GUI. You need to have permission to use commands, so in singleplayer cheats have to be enabled.

- **Record** - start and stop recording, then save it.
- **Recordings** - play, preview, trim, rename or delete recordings and add them to scenes.
- **Scenes** - play scenes and change player name, delay and speed of their elements.
- **Playing** - pause or stop playbacks or watch them from actor's point of view.
- **Settings** - all settings, with descriptions displayed after hovering over their names.

### With commands

- Use ```/mocap record <name>``` to start recording yourself and ```/mocap stop``` to stop and save it.
- Use ```/mocap play <name>``` to play the recording, and ```/mocap stop``` to stop it.
- You can also create scenes to which you can add multiple recordings or other scenes, with parameters like player name, position offset, or start delay.
- To add a recording to a scene use ```/mocap scenes add_to <scene> <recording> [delay] [player_name] [skin_source] [skin]``` (you can skip arguments in square brackets). The scene is created if it doesn't exist yet.
- To play a scene use ```/mocap play <scene>```. If there is also a recording with the same name, put a dot before name of the scene.
- By putting a dot before name, when using ```/mocap scenes add_to (...)```, you can also add scenes to other scenes.
- To record other players or multiple players at once use ```/mocap recording start <players>```, then ```/mocap recording stop``` and ```/mocap recording save <name>```.

### Voice chat

If [Simple Voice Chat](https://modrinth.com/plugin/simple-voice-chat) is installed on the server, voices of recorded players are saved in recordings and played by actors. Everyone who is recorded should know about it. It can be disabled with ```/mocap settings recording record_voice false```.

### Compatibility

Recordings and scenes made with the original version of this mod can be used without any changes. Recordings made with this version can also be played by the original one, just without things that it doesn't support, like voices and explosions.

### Useful commands and settings
```
/mocap recording start_with <name> - Starts recording and playback at the same time
/mocap recordings trim <name> <start> <end> [new_name] - Saves part of a recording, e.g. from 1.5s to 10s or to "end"
/mocap playback start_at <name> <x> <y> <z> - Plays it somewhere else, use ~ ~ ~ for your position
/mocap playback preview <name> - Shows where actors will start
/mocap playback pov start [id] [actor] - Shows playback from actor's point of view
/mocap playback modifiers set time speed <speed> - Changes speed of playbacks started by you
/mocap settings playback invulnerable_playback false - Allows actors to be hit
/mocap settings playback knockback true - Allows actors to receive knockback when they are hit
/mocap settings playback drop_items_on_death true - Makes killed actors drop their items
/mocap settings playback actor_health 40 - Gives actors 20 hearts
/mocap settings playback hit_range 1 - Allows actors to hit players and mobs
/mocap settings playback deduplicate_entities true - Shows mobs recorded in multiple recordings of a scene only once
/mocap settings playback voice_distance 32 - Changes range of recorded voices
/mocap settings recording track_entities * - Records all mobs and other entities
```

### Commands
```
/mocap record, play, stop - Shorter versions of the most used commands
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
