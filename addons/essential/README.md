# Mocap Plus - Essential

Makes [Essential](https://modrinth.com/mod/essential) cosmetics and emotes show up in mocap recordings. Actors wear what the player wore while recording and play the emotes at the same time. Old recordings need to be redone.

`/mocap settings addons essential show_cosmetics false` plays actors without them.

Needs [Mocap Plus](https://modrinth.com/mod/mocap-plus) 1.5.4 or newer. Needed on the server, for the recorded player and for everyone who wants to see the cosmetics. Players without Essential see the actors without them.

Not affiliated with Essential. It doesn't contain or change any code of Essential and doesn't unlock anything: actors only show cosmetics the recorded player was wearing.

## Building

Put the Mocap Plus jar in `libs/fabric`, the jar that Essential downloads to `.minecraft/essential/Essential (fabric_<version>).jar` in `libs/essential`, kotlin-stdlib, kotlinx-serialization-core, kotlinx-serialization-json and elementa from `.minecraft/essential/libraries` in `libs/nested` and run `gradlew build`. Each Minecraft version is on its own branch.
