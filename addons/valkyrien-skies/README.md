# Mocap Plus - Valkyrien Skies

Keeps actors on moving [Valkyrien Skies](https://modrinth.com/mod/valkyrien-skies) ships. The ship moves like it did while recording and the actors stay at the same place on it.

**How to use it**
1. Install [Mocap Plus](https://modrinth.com/mod/mocap-plus), Valkyrien Skies and this addon
2. Record with `/mocap record <name>` and stop with `/mocap stop`
3. Play it with `/mocap play <name>`

Only the server needs this addon. Recordings from before you installed it need to be redone.

If you only want the players to move: `/mocap settings addons valkyrien_skies replay_ships false`

## Building

Put the Mocap Plus and Valkyrien Skies jars in `libs/fabric` and `libs/neoforge` (with `-local` at the end of the name there), the libraries from inside of Valkyrien Skies in `libs/nested` and run `gradlew build`.
