# Mocap Plus - Better Combat

Makes [Better Combat](https://modrinth.com/mod/better-combat) attacks show up in mocap recordings. Actors swing with the same animations as the recorded player, also with two weapons.

**How to use it**
1. Install [Mocap Plus](https://modrinth.com/mod/mocap-plus), Better Combat and this addon
2. Record with `/mocap record <name>` and stop with `/mocap stop`
3. Play it with `/mocap play <name>`

Only the server needs this addon. Recordings from before you installed it need to be redone.

Might also work with the original [Motion Capture](https://modrinth.com/mod/motion-capture) 1.4-alpha-10.

## Building

Put the Mocap Plus, Better Combat, Cloth Config and Player Animation Library jars in `libs/fabric` and `libs/neoforge` and run `gradlew build`. Each Minecraft version is on its own branch.
