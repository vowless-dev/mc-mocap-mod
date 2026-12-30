# Mocap Plus - Iron's Spells

Makes [Iron's Spells 'n Spellbooks](https://modrinth.com/mod/irons-spells-n-spellbooks) spells show up in mocap recordings. Actors cast them for real, also charged and continuous ones.

**How to use it**
1. Install [Mocap Plus](https://modrinth.com/mod/mocap-plus), Iron's Spells and this addon
2. Record with `/mocap record <name>` and stop with `/mocap stop`
3. Play it with `/mocap play <name>`

Only the server needs this addon. Recordings from before you installed it need to be redone.

If the spells shouldn't hurt anyone: `/mocap settings addons irons_spells spells_hurt false`

## Building

Put the jars of Mocap Plus, Iron's Spells and the mods it needs in `libs/neoforge` and run `gradlew build`. `gradlew runClient -PclientTest` tests it in the game. Each Minecraft version is on its own branch.
