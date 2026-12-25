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
- nearby entities and riding them
- items in chests and other containers, text of signs
- explosions
- voice chat (with Simple Voice Chat)

After you save recording, you can create a scene, to which you can add multiple recordings or other scenes, with parameters like player name, position offset, or start delay.

It is based on [Motion Capture](https://modrinth.com/mod/motion-capture) by mt1006 and replaces it, so don't install both.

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
/mocap playback start_at <name> <x> <y> <z> - Play somewhere else
/mocap playback preview <name> - Show where actors start
/mocap playback pov start - Watch from actor's point of view
/mocap playback modifiers set time speed <speed>
/mocap settings [...]
/mocap help
```

Recordings from the original mod work here. Recordings made here also work in its 1.4 alphas, just without voice, explosions and other things that it doesn't have.

# Example

Simple example of one recording used 4 times in a scene with time and position offset

![](https://raw.githubusercontent.com/mt1006/mc-mocap-mod/_common/screenshots/example1.png)

One recording of climbing stairs used multiple times in a scene with start delay

![](https://raw.githubusercontent.com/mt1006/mc-mocap-mod/_common/screenshots/example2.png)
