# AWhitelist

[English](README.md) | 中文

AWhitelist 是一个用于替代原版白名单功能的 Minecraft 模组，特别适用于离线模式服务器。原版白名单在离线模式下存在兼容性问题，AWhitelist 提供了更友好的解决方案。

## 支持平台与版本

- Forge：Minecraft 1.20.1
- NeoForge：Minecraft 1.21.1

## 安装说明

- **仅服务端安装：** 请将本模组安装在服务器端，客户端安装无效。
- **关闭原版白名单：** 启用本模组后，请不要同时启用服务端原版白名单功能；在 `server.properties` 中保持 `white-list=false`。

## 构建

- `gradle build`：构建 Forge 1.20.1 版本，并将产物复制到 `build/libs/awhitelist-1.0.0-forge-1.20.1.jar`。
- `gradle buildForge1201`：仅构建 Forge 1.20.1 版本。
- `gradle buildNeoForge1211`：仅构建 NeoForge 1.21.1 版本，并将产物复制到 `build/libs/awhitelist-1.0.0-neoforge-1.21.1.jar`。
- `gradle buildAllVersions`：同时构建两个受支持版本。

## 指令说明

- `/awhitelist add <playerName>`：将玩家添加到 AWhitelist 白名单。
- `/awhitelist reload`：从配置文件（`config/awhitelist.json`）重新加载 AWhitelist 白名单。
- `/awhitelist list`：列出当前所有在 AWhitelist 白名单中的玩家。
