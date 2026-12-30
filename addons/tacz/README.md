# Mocap Plus - TaCZ

Makes [TaCZ](https://modrinth.com/mod/timeless-and-classics-zero) guns show up in mocap recordings. Actors aim, shoot and reload like the recorded player, with real bullets.

**How to use it**
1. Install [Mocap Plus](https://modrinth.com/mod/mocap-plus), TaCZ and this addon
2. Record with `/mocap record <name>` and stop with `/mocap stop`
3. Play it with `/mocap play <name>`

Only the server needs this addon. Recordings from before you installed it need to be redone.

If the bullets shouldn't hurt anyone: `/mocap settings addons tacz bullets_hurt false`

## Building

Put the Mocap Plus and TaCZ jars in `libs/neoforge`, the libraries from inside of TaCZ in `libs/nested-neoforge` and run `gradlew build`. `gradlew runClient -PclientTest` tests it in the game. Each Minecraft version is on its own branch.
