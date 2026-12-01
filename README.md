# rxin Client

**rxin** is a client-side Minecraft mod for Fabric 1.21.4, with a modular feature system and configurable interface.

## Features

- **142 registered modules** across 7 categories; module behavior is being audited and runtime-tested
- **ClickGUI** with draggable/collapsible panels, module search, interactive settings, and keybind capture
- **HUD System** with 16 draggable, configurable elements
- **Config System** — persistent JSON configs with multi-profile support
- **Command System** — `.help`, `.toggle`, `.config`, `.bind`, and more

## Installation

1. Install [Fabric Loader](https://fabricmc.net/use/) for Minecraft 1.21.4
2. Download `rxin-1.21.4-remapped.jar` from Releases or build it yourself
3. Place the JAR in your `.minecraft/mods` folder
4. Launch Minecraft with the Fabric profile

## Building from Source

### Prerequisites
- Java 21 or higher
- Git

### Steps

```bash
git clone https://github.com/filbertsy/rxinClient
cd rxinClient
gradle wrapper --gradle-version 8.11
./gradlew build
```

The compiled JAR will be at `build/libs/rxin-1.21.4-remapped.jar`.

## Usage

| Action | Default |
|---|---|
| Open ClickGUI | Right Shift |
| Open HUD Editor | None (set in GUI) |
| Command prefix | `.` (dot) |

## Module Categories

| Category | Modules |
|---|---:|
| Combat | 30 |
| Movement | 22 |
| Render | 29 |
| Player | 18 |
| World | 17 |
| Misc | 16 |
| Exploit | 10 |

## Commands

| Command | Description |
|---|---|
| `.help` | List all commands |
| `.modules [category]` | List modules |
| `.toggle <module>` | Toggle a module |
| `.bind <module> <key>` | Set a keybind |
| `.config save [name]` | Save configuration |
| `.config load [name]` | Load configuration |
| `.config list` | List configs |
| `.info` | Client information |
| `.friends add/remove/list` | Friend management |
| `.clear` | Clear chat |

## Implementation Status

All 142 module classes are registered. Registration does not mean every feature has passed an in-game test; see `MODULE_STATUS.md` for the current inventory and verification notes.

## License

MIT License
