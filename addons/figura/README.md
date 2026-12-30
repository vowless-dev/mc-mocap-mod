# Mocap Plus - Figura

Records [Figura](https://modrinth.com/mod/figura) avatars and their pings. Built into [Mocap Plus](https://modrinth.com/mod/mocap-plus) 1.5.10 and newer.

`/mocap settings addons figura show_avatars false` plays actors with their normal skin.

Mocap Plus has to be on the server and on the client of everyone who should see the avatars. Avatars have to be uploaded to Figura, otherwise only their owner sees them on actors. Don't install Figura itself on NeoForge servers, it crashes them.

## Building

Built with the rest of Mocap Plus, see its [README](../../README.md#building). Put the jars of Mocap Plus and Figura in `versions/<version>-<loader>/libs/<loader>` and the luaj libraries from inside of Figura into `libs/nested`.
