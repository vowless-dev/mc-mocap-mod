# Mocap Plus - Emotecraft

Makes [Emotecraft](https://modrinth.com/plugin/emotecraft) emotes show up in mocap recordings. Your own emotes work too.

**How to use it**
1. Install [Mocap Plus](https://modrinth.com/mod/mocap-plus), Emotecraft and this addon
2. Record with `/mocap record <name>` and stop with `/mocap stop`
3. Play it with `/mocap play <name>`

Only the server needs this addon. Recordings from before you installed it need to be redone.

Fork of the [compatibility layer](https://modrinth.com/mod/mocap-ec-comp-layer) by mt1006 and LOUDO. Don't install both.

Might also work with the original [Motion Capture](https://modrinth.com/mod/motion-capture) 1.4-alpha-10.

![](https://raw.githubusercontent.com/mt1006/mc-mocap-ec-comp/_common/screenshots/example1.png)

## Building

Put the Mocap Plus, Emotecraft and Player Animation Library jars in `libs/fabric` and `libs/neoforge` and run `gradlew build`. Each Minecraft version is on its own branch. You also need `services-*.jar` (it's inside the Player Animation Library jar) in `libs/nested`.
