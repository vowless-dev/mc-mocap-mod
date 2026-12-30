# Mocap Plus - Figura

Makes [Figura](https://modrinth.com/mod/figura) avatars show up in mocap recordings, with their pings. Old recordings need to be redone.

`/mocap settings addons figura show_avatars false` plays actors with their normal skin.

Needs [Mocap Plus](https://modrinth.com/mod/mocap-plus) 1.5.4 or newer. Needed on the server and for everyone who wants to see the avatars. Don't install Figura itself on NeoForge servers, it crashes them.

Avatars have to be uploaded to Figura, otherwise only their owner sees them on actors.

## Building

Put the Mocap Plus and Figura jars in `libs/fabric`, `libs/neoforge` and `libs/forge`, the luaj libraries from inside of Figura in `libs/nested` and run `gradlew build`. Each Minecraft version is on its own branch.
