# Mocap Plus - Sable

Keeps actors on moving [Sable](https://modrinth.com/mod/sable) structures. The structure moves like it did while recording and the actors stay at the same place on it.

**How to use it**
1. Install [Mocap Plus](https://modrinth.com/mod/mocap-plus), Sable and this addon
2. Record with `/mocap record <name>` and stop with `/mocap stop`
3. Play it with `/mocap play <name>`

Only the server needs this addon. Recordings from before you installed it need to be redone.

If you only want the players to move: `/mocap settings addons sable replay_structures false`

## Building

Put the Mocap Plus and Sable jars in `libs/fabric` and `libs/neoforge`, the jars from inside of Sable in `libs/fabric` and `libs/nested-neoforge` and run `gradlew build`.
