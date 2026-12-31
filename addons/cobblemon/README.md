# Mocap Plus - Cobblemon

Lets [Cobblemon](https://modrinth.com/mod/cobblemon) Pokemon appear in playbacks, also the ones players sent out. Built into [Mocap Plus](https://modrinth.com/mod/mocap-plus) 1.5.12 and newer.

Pokemon are recorded like other mobs, so add them to the tracked entities first:
`/mocap settings recording track_entities @vehicles;@projectiles;@items;cobblemon:pokemon`

Cobblemon removes a Pokemon that has an owner but isn't in the party of that owner, which is what the copy of a sent out Pokemon is. The addon takes the owner away from Pokemon in playbacks, and marks them as busy, so nobody can battle them.

## Building
Built with the rest of Mocap Plus, see its [README](../../README.md#building). Put the jars of Mocap Plus, Cobblemon and Kotlin for Forge or Fabric Language Kotlin in `versions/<version>-<loader>/libs/<loader>`. Cobblemon doesn't start in the Fabric development client, the Fabric test runs in a normal game (`prodm2.init.gradle` in the scripts of the handoff).
