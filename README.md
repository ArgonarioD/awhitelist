# AWhitelist

English | [中文](README_zh.md)

AWhitelist is a Minecraft mod designed to replace the vanilla whitelist system, providing better support for offline mode servers. The vanilla whitelist is not friendly to offline mode, so AWhitelist offers a more robust solution.

## Supported Platforms & Versions

- Forge: Minecraft 1.20.1
- NeoForge: Minecraft 1.21.1

## Installation

- **Server-side only:** Install this mod on your server. Installing on the client has no effect.
- **Disable vanilla whitelist:** After enabling this mod, do not also enable the server's vanilla whitelist. Keep `white-list=false` in `server.properties`.

## Build

- `gradle build`: builds the Forge 1.20.1 jar and copies it to `build/libs/awhitelist-1.0.0-forge-1.20.1.jar`.
- `gradle buildForge1201`: builds only the Forge 1.20.1 jar.
- `gradle buildNeoForge1211`: builds only the NeoForge 1.21.1 jar and copies it to `build/libs/awhitelist-1.0.0-neoforge-1.21.1.jar`.
- `gradle buildAllVersions`: builds both supported jars.

## Commands

- `/awhitelist add <playerName>`: Adds a player to the AWhitelist.
- `/awhitelist reload`: Reloads the AWhitelist from the configuration file (`config/awhitelist.json`).
- `/awhitelist list`: Lists all players currently on the AWhitelist.
