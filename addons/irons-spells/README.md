# Mocap Plus - Iron's Spells

Records [Iron's Spells 'n Spellbooks](https://modrinth.com/mod/irons-spells-n-spellbooks) spells. Actors cast them for real, also charged and continuous ones. Built into [Mocap Plus](https://modrinth.com/mod/mocap-plus) 1.5.10 and newer.

`/mocap settings addons irons_spells spells_hurt false` stops the spells of actors from hurting anyone.

## Building

Built with the rest of Mocap Plus, see its [README](../../README.md#building). Put the jars of Mocap Plus, Iron's Spells and the mods it needs in `versions/<version>-<loader>/libs/<loader>`. `gradlew :<version>-neoforge:runClient -PclientTest` tests it in the game.
