# Mocap Plus - Trinkets

Records items in slots of [Trinkets Updated](https://modrinth.com/mod/trinkets-updated), also cosmetic and hidden ones. Actors wear them, but the items have no effects. Built into [Mocap Plus](https://modrinth.com/mod/mocap-plus) 1.5.10 and newer.

## Building

Built with the rest of Mocap Plus, see its [README](../../README.md#building). Put the jars of Mocap Plus and Trinkets Updated in `versions/<version>-<loader>/libs/<loader>` and the libraries from inside of Trinkets Updated into `libs/nested`. `gradlew :<version>-fabric:runClientGameTest` and `gradlew :<version>-neoforge:runClient -PclientTest` test it in the game.
