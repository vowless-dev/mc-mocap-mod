# Mocap Plus - playerAnimator

Records animations that mods play with [playerAnimator](https://modrinth.com/mod/playeranimator), when they come from its registry (most mods load their animations into it). Built into [Mocap Plus](https://modrinth.com/mod/mocap-plus) 1.5.12 and newer.

The client of the recorded player sends which animations it plays, and the clients of the players watching play them on the actor. So everyone needs Mocap Plus and playerAnimator on the client too. Animations that a mod builds in code have no name in the registry and aren't recorded.

## Building
Built with the rest of Mocap Plus, see its [README](../../README.md#building). Put the jars of Mocap Plus and playerAnimator in `versions/<version>-<loader>/libs/<loader>`.
