# Mocap Plus - Combat Roll

Makes [Combat Roll](https://modrinth.com/mod/combat-roll) rolls show up in mocap recordings. Actors roll in the same direction as the recorded player, with the animation.

**How to use it**
1. Install [Mocap Plus](https://modrinth.com/mod/mocap-plus), Combat Roll and this addon
2. Record with `/mocap record <name>` and stop with `/mocap stop`
3. Play it with `/mocap play <name>`

Only the server needs this addon. Recordings from before you installed it need to be redone.

Might also work with the original [Motion Capture](https://modrinth.com/mod/motion-capture) 1.4-alpha-10.

## Building

Put the Mocap Plus, Combat Roll, Cloth Config and Player Animation Library jars in `libs/fabric` and `libs/neoforge` and run `gradlew build`. Each Minecraft version is on its own branch.
