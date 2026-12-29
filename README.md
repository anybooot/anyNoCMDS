<div align="center">

# anyNoCMDS

**A lightweight, group-based command whitelist & tab-complete filter for Minecraft Paper servers.**

[![Java](https://img.shields.io/badge/Java-17%2B-orange?style=for-the-badge&logo=openjdk)](https://adoptium.net/)
[![Paper API](https://img.shields.io/badge/Paper_API-1.20.4%2B-blue?style=for-the-badge)](https://papermc.io/)
[![LuckPerms](https://img.shields.io/badge/LuckPerms-5.5-brightgreen?style=for-the-badge)](https://luckperms.net/)
[![AuthMe](https://img.shields.io/badge/AuthMe_Reloaded-Optional-yellow?style=for-the-badge)](https://github.com/AuthMe/AuthMeReloaded)

[Features](#-features) • [Installation](#-installation) • [Configuration](#-configuration) • [AuthMe Integration](#-authme-reloaded-integration) • [Commands](#-commands) • [Permissions](#-permissions) • [Building](#-building-from-source)

</div>

---

## ✨ Features

- **Group-Based Filtering** — Define which commands each LuckPerms group can see and execute.
- **Command Whitelist** — Allow only explicitly permitted commands per group.
- **Subcommand Blacklist** — Block specific subcommands (e.g. `help about`) while keeping the main command usable.
- **Tab-Completion & Command List Filtering** — Filters `PlayerCommandSendEvent` and `TabCompleteEvent` to hide unauthorized commands.
- **Namespace Protection** — Prevents bypassing restrictions using namespaced commands such as `/minecraft:help`.
- **Optional AuthMe Reloaded Integration** — Restrict unauthenticated players strictly to `before-login` commands and automatically restore normal `anyNoCMDS` filtering the instant they log in or register (no reconnect required).
- **Custom Denied Messages** — Global and per-group denied messages with MiniMessage formatting (`CHAT`, `ACTIONBAR`, or `CHAT_AND_ACTIONBAR`).
- **In-Game Management** — Add/remove whitelist commands and blacklist subcommands, inspect configs, and reload live without restarting.
- **Zero Hard Dependency on AuthMe** — Works identically whether AuthMe Reloaded is installed or not.

---

## 📦 Requirements & Dependencies

### Required
- **Java 17+**
- **Paper 1.20.4+** (API `1.20`)
- **[LuckPerms](https://luckperms.net/) 5.5+**

### Optional (`softdepend`)
- **[AuthMe Reloaded](https://github.com/AuthMe/AuthMeReloaded)** — Enables pre-login command filtering.
- **[ProtocolLib](https://github.com/dmulloy2/ProtocolLib)**

---

## 🚀 Installation

1. Download `anyNoCMDS-1.0.0.jar` from [Releases](https://github.com/anybooot/anyNoCMDS/releases) (or build it from source).
2. Stop your Minecraft server.
3. Place the JAR file into your `plugins/` folder.
4. Ensure **LuckPerms** is installed (and **AuthMe Reloaded** if you want pre-login filtering).
5. Start your server — `plugins/anyNoCMDS/config.yml` will be generated automatically.

---

## 🔐 AuthMe Reloaded Integration

When **AuthMe Reloaded** is installed and `AuthMe.enabled` is set to `true`:

### Before Login / Register
While a player is **not** authenticated in AuthMe:
- They can **only see** commands listed in `AuthMe.before-login`.
- Tab-completion is filtered strictly to `before-login` commands.
- Any command not in `before-login` (including namespaced variants like `/minecraft:help`) is blocked with the existing `anyNoCMDS` denied message.
- Commands in `before-login` work whether configured with or without a leading `/` (case-insensitive).

### Immediately After Login / Register
As soon as AuthMe fires `LoginEvent` or `RegisterEvent`:
- The `before-login` restriction is completely lifted for that player.
- `player.updateCommands()` is called immediately — **no reconnect required**.
- `anyNoCMDS` returns strictly to its normal group-based filtering rules.
- If a player logs out (`LogoutEvent`), commands are updated back to `before-login`.

> If AuthMe is **not** installed, or if `AuthMe.enabled: false`, this integration is completely disabled and `anyNoCMDS` behaves normally.

---

## ⚙️ Configuration

Example `config.yml`:

```yaml
messages:
  prefix: "anyNoCMDS > "
  command_denied: "No such command."
  subcommand_denied: "You cannot use this subcommand."
  no_permission: "<red>You don't have permission to do this."
  no_such_subcommand: "<red>No subcommand by that name."
  config_reloaded: "<yellow>Configuration reloaded."
  added_to_whitelist: "<yellow>Whitelisted command <gold>%s <yellow>for group <gold>%s"
  removed_from_whitelist: "<yellow>Removed command <gold>%s <yellow>from group <gold>%s"
  added_to_blacklist: "<yellow>Blacklisted subcommand <gold>%s <yellow>for group <gold>%s"
  removed_from_blacklist: "<yellow>Removed subcommand <gold>%s <yellow>from group <gold>%s"
  group_doesnt_exist: "<red>Group doesn't exist or error occurred."
  invalid_command: "<red>Invalid command."

# Message type: CHAT, ACTIONBAR, CHAT_AND_ACTIONBAR
message_type: CHAT

# Sound settings when a command is denied
command_denied_sound:
  enabled: false
  key: "entity.villager.no"
  volume: 1.0
  pitch: 1.0

# Permission groups (all except "default" require anynocmds.group.<group_name>)
groups:
  default:
    commands:
      - "help"
      - "spawn"
      - "bal"
      - "balance"
      - "baltop"
      - "pay"
      - "r"
      - "msg"
      - "tpa"
      - "tpahere"
      - "tpaccept"
      - "tpdeny"
      - "warp"
    subcommands:
      - "help about"
    custom_command_denied_message: ""
  admin:
    commands:
      - "*"
    subcommands: []
    custom_command_denied_message: ""

# Hide commands not in any group's whitelist from tab completion
hide_unknown_commands: false

# Optional AuthMe Reloaded integration
AuthMe:
  enabled: true
  before-login:
    - login
    - register
    - l
    - reg

# Debug logging
debug: false
```

---

## 🛠️ Commands

**Base command:** `/anynocmds`  
**Aliases:** `/anc`, `/cmdwhitelist`, `/cw`

| Command | Description |
|---|---|
| `/anynocmds help` | Displays available commands |
| `/anynocmds reload` | Reloads `config.yml` without restarting |
| `/anynocmds whitelist` | Manages allowed commands for a group |
| `/anynocmds blacklist` | Manages blocked subcommands for a group |
| `/anynocmds list` | Lists configured groups and entries |
| `/anynocmds dump` | Dumps plugin configuration data |

---

## 🔑 Permissions

| Permission | Description |
|---|---|
| `anynocmds.admin` | Grants access to `/anynocmds` administrative commands |
| `anynocmds.group.<group_name>` | Assigns a player to the specified config group (not needed for `default`) |
| `anynocmds.bypass` | Bypasses all `anyNoCMDS` command and tab-complete restrictions |

---

## 🏗️ Building from Source

```bash
git clone https://github.com/anybooot/anyNoCMDS.git
cd anyNoCMDS
mvn clean package
```

The shaded JAR will be created at:

```text
target/anyNoCMDS-1.0.1.jar
```

---

## 📊 Compatibility

| Component | Details |
|---|---|
| **Build target** | Java 17 / Paper API `1.20.4-R0.1-SNAPSHOT` (`api-version: 1.20`) |
| **LuckPerms API** | `5.5` (shaded) |
| **AuthMe Reloaded API** | `5.6.0-SNAPSHOT` (`provided`, optional at runtime) |
| **Paper 26.3 / 26.4 / 26.4.1** | Core events (`PlayerCommandSendEvent`, `PlayerCommandPreprocessEvent`, `TabCompleteEvent`) verified present in `paper-api:26.4.1.build.94-beta`; note that Paper 26.4.1 API requires **Java 25** to compile natively against it |

---

## 🐛 Support & Issues

- [Report a Bug](https://github.com/anybooot/anyNoCMDS/issues)
- [Request a Feature](https://github.com/anybooot/anyNoCMDS/issues)
- [View Source Code](https://github.com/anybooot/anyNoCMDS)

---

<div align="center">

**Developed by [Anyboot](https://github.com/anybooot)**

</div>
