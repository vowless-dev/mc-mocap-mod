# Mocap Plus - Essential

Records [Essential](https://modrinth.com/mod/essential) cosmetics and emotes. Actors wear what the player wore while recording and play the emotes at the same time. Built into [Mocap Plus](https://modrinth.com/mod/mocap-plus) 1.5.10 and newer.

`/mocap settings addons essential show_cosmetics false` plays actors without them.

Mocap Plus has to be on the server, on the client of the recorded player and on the client of everyone who should see the cosmetics. Players without Essential see the actors without them.

Not affiliated with Essential. It doesn't contain or change any code of Essential and doesn't unlock anything: actors only show cosmetics the recorded player was wearing.

## Building

Built with the rest of Mocap Plus, see its [README](../../README.md#building). Put the jar of Mocap Plus in `versions/<version>-<loader>/libs/<loader>` and the jar Essential downloads to `.minecraft/essential/Essential (fabric_<version>).jar` into `libs/essential`, and kotlin-stdlib, kotlinx-serialization-core, kotlinx-serialization-json and elementa from `.minecraft/essential/libraries` into `libs/nested`.
