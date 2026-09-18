<img src="common/src/main/resources/assets/reverse_third_person_move/icon.png" width="96" align="right" alt="">

# Reverse Third-Person Move

In Minecraft's front-facing third-person view (the third camera mode, where you look at your character head-on),
the controls fight you: pressing `W` walks your character *towards* the screen, and moving the mouse up
tilts the view in a way that feels inverted because you are watching yourself from the front.

This mod flips those inputs while that camera mode is active, so the controls match what you see on screen.
Everything is restored automatically as soon as you switch back to first person or the normal over-the-shoulder view.

- **Client-side only.** Nothing is sent to the server; it works on vanilla servers and on singleplayer worlds.
- **Runs on Fabric, NeoForge and Forge** from a single common code base.
- **Four independent toggles**, so you can flip only what you want.

## Toggles

| Toggle    | Default | What it reverses                                               |
|-----------|---------|----------------------------------------------------------------|
| `moveZ`   | `true`  | Forward / backward movement (`W` / `S`)                        |
| `moveX`   | `true`  | Strafing (`A` / `D`)                                           |
| `cameraY` | `true`  | Vertical mouse look (pitch)                                    |
| `cameraX` | `false` | Horizontal mouse look (yaw)                                    |

All four only take effect in the front-facing third-person view.

## Commands

There is a single command, `/rtpm`. It prints an interactive panel into the chat:

```
Reverse Third-Person Move — click a button to toggle
 moveZ   [ ON ]  Forward / backward (W / S)
 moveX   [ ON ]  Strafing (A / D)
 cameraY [ ON ]  Vertical mouse look (pitch)
 cameraX [ OFF ] Horizontal mouse look (yaw)
```

Click a `[ ON ]` / `[ OFF ]` button to flip that toggle. The change applies immediately and is saved right away.
There are no subcommands and no arguments to remember.

The command and the button clicks are both handled entirely on the client and never reach the server.

## Configuration file

Settings live in `config/reverse_third_person_move.json` inside your game directory:

```json
{
  "move_z": true,
  "move_x": true,
  "camera_y": true,
  "camera_x": false
}
```

The file is written whenever you flip a toggle, so you normally never need to edit it by hand.
If the file is missing or unreadable, the defaults above are used.

## Installation

Requires **Minecraft 26.1** and one of:

| Loader   | Version         |
|----------|-----------------|
| Fabric   | Loader 0.19.5+  |
| NeoForge | 26.1.0.19-beta+ |
| Forge    | 26.1-62.0.9+    |

Drop the jar for your loader into your `mods` folder. The mod is client-side only — do not install it on a server.

> Forge support is experimental and gets less testing than Fabric and NeoForge.

## Building from source

You need a **Java 25** JDK.

```bash
./gradlew build
```

Each loader's jar is produced in `<loader>/build/libs`, for example `fabric/build/libs`. There is also a
`mergeLoaderJars` task that packs the Fabric and NeoForge jars into a single multi-loader jar in `build/libs`.

## How it works

The mod is implemented entirely with Mixins in the `common` project, with no loader-specific APIs:

- `KeyboardInputMixin` negates the movement vector after `KeyboardInput#tick` has built it, instead of faking
  key states. Key bindings keep reporting what is physically pressed, so other mods reading them are unaffected.
- `MouseHandlerMixin` negates the yaw and pitch deltas passed to `LocalPlayer#turn`.
- `ClientPacketListenerMixin` registers `/rtpm` into the client's command tree every time the server sends a
  command tree, and intercepts the command before it is sent so it executes locally.
- `ScreenMixin` intercepts the chat button clicks. They are `ClickEvent.Custom` events, which vanilla would
  forward to the server as a packet; the mixin catches the ones belonging to this mod and handles them locally.

Because boat steering reads the raw key states rather than the movement vector, boat controls are currently
**not** reversed.

## License

[MIT](LICENSE)
