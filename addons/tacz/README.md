# Mocap Plus - TaCZ

Records [TaCZ](https://modrinth.com/mod/timeless-and-classics-zero) guns. Actors aim, shoot and reload like the recorded player, with real bullets. Built into [Mocap Plus](https://modrinth.com/mod/mocap-plus) 1.5.10 and newer.

`/mocap settings addons tacz bullets_hurt false` stops the bullets of actors from hurting anyone.

## Building

Built with the rest of Mocap Plus, see its [README](../../README.md#building). Put the jars of Mocap Plus and TaCZ in `versions/<version>-<loader>/libs/<loader>` and the libraries from inside of TaCZ into `libs/nested-neoforge`. `gradlew :<version>-neoforge:runClient -PclientTest` tests it in the game.
