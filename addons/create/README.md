# Mocap Plus - Create

Records [Create](https://modrinth.com/mod/create) and [Create Fly](https://modrinth.com/mod/create-fly) trains and the players on them. Also works with seats and other contraptions, but those have to be running during the playback. Built into [Mocap Plus](https://modrinth.com/mod/mocap-plus) 1.5.10 and newer.

- `/mocap settings addons create replay_trains false` only plays the players, the train stays where it is.
- `/mocap settings addons create sync_with_contraption false` lets actors move the moment a contraption starts, a bit before players see it move.

With Create Fly, Mocap Plus should also be on the client of players standing on trains, otherwise they're recorded a few blocks behind their real spot.

## Building

Built with the rest of Mocap Plus, see its [README](../../README.md#building). Put the jars of Mocap Plus and Create in `versions/<version>-<loader>/libs/<loader>`.
