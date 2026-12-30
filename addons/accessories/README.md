# Mocap Plus - Accessories

Records items in slots of [Accessories](https://modrinth.com/mod/accessories), also cosmetic and hidden ones. Actors wear them, but the items have no effects or abilities.

Needs [Mocap Plus](https://modrinth.com/mod/mocap-plus) 1.5.4 or newer. Only needed on the server.

## Building

Put the Mocap Plus, Accessories and owo-lib jars in `libs/fabric` and `libs/neoforge`, the libraries from inside of owo-lib in `libs/nested` and run `gradlew build`. `gradlew runClientGameTest` and `gradlew :neoforge:runClient -PclientTest` test it in the game. Each Minecraft version is on its own branch.
