# Mocap Plus - Create

Records [Create](https://modrinth.com/mod/create) and [Create Fly](https://modrinth.com/mod/create-fly) trains and the players on them. Also works with seats and other contraptions, but those have to be running during the playback.

## Settings

- `/mocap settings addons create replay_trains false` only plays the players, without moving the train.
- `/mocap settings addons create sync_with_contraption false` lets actors move at once when the contraption under them starts. Players get the start of a contraption a bit later than the server, so by default actors wait that moment and players see them start together with it.

Needs [Mocap Plus](https://modrinth.com/mod/mocap-plus) 1.5.4 or newer on the server. With Create Fly it should also be on the players' game: the server sees players standing on a moving train behind their real place, so their game tells it where they stand.

## Building

Put the Mocap Plus and Create jars of a version in `versions/<version>-<loader>/libs/<loader>` and run `gradlew build`. All versions are built from the same sources with [Stonecutter](https://stonecutter.kikugie.dev/).
