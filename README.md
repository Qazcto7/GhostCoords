# 👻 GhostCoords

**Never lose your stuff again!**  
**GhostCoords** is a lightweight, 100% **client-side** Fabric mod for **Minecraft 26.4 & 26.4.1** that automatically remembers where you died and displays your exact death coordinates privately in chat—visible **only to you**.

Works seamlessly in **Singleplayer** and on **any Multiplayer server** (Vanilla, Paper, Spigot, Fabric, Realms, LAN, and legacy servers via ViaFabricPlus) with zero server-side installation required.

---

## ✨ Features

- **Automatic Death Tracking:** Records your exact **X, Y, Z** coordinates, **dimension** (`Overworld`, `The Nether`, `The End`, or custom dimensions), **world/server**, **cause of death**, and **timestamp** the instant you die.
- **100% Private & Client-Side:** Commands run strictly on your client via Fabric's Client Command API. No packets are sent to the server and no other player can see your command or death location.
- **Works Everywhere:** Full support for Singleplayer and Multiplayer, keeping separate death records per world and per server (with a warning if a fallback coordinate comes from another world/server).
- **Fail-Safe Detection + Vanilla Recovery:** Listens to both the death screen (`DeathScreen`) and combat kill packets (`ClientboundPlayerCombatKillPacket`), so even servers with `doImmediateRespawn` enabled are covered. Also recovers vanilla Minecraft's client-side `lastDeathLocation` (Recovery Compass data) if available.
- **Interactive Chat Buttons:**
  - Click coordinates or **`[Copy to Clipboard]`** to copy `X Y Z` directly to your clipboard.
  - Click **`[Teleport /tp]`** to pre-fill a cross-dimensional `/execute in <dimension> run tp @s X Y Z` command in your chat box (automatically adapted to `/tp X Y Z` on legacy `< 1.13` servers via ViaFabricPlus).
- **Persistent Storage:** Saved atomically to `.minecraft/config/ghostcoords.json` so your coordinates survive restarts and disconnects.

---

## 🧩 Optional Mod Integrations (Zero Hard Dependencies)

GhostCoords runs completely standalone (requiring only Fabric API), and automatically enhances itself when these mods are installed:

- **Mod Menu (`modmenu`):** Full native config screen accessible from Mod Menu (or via `/ghostcoords config`) to toggle auto-show on death, teleport button, cause of death, and mod integrations.
- **Waystones (`waystones`):** Automatically displays your **nearest activated Waystone** in the same dimension as your death, including exact distance in blocks and click-to-copy Waystone coordinates.
- **ViaFabricPlus (`viafabricplus`):** Detects translated multiplayer server protocol versions, displays a `[Via <version>]` badge, and adapts `[Teleport /tp]` to legacy `/tp X Y Z` syntax on pre-1.13 servers.
- **Performance & Utility Mods:** Verified conflict-free with Sodium, Lithium, ImmediatelyFast, ScalableLux, Dynamic FPS, Better Block Entities, Clumps, ClientTweaks, PacketFixer, Balm, Shogi, and SiliciumX.

---

## ⌨️ Commands

All commands are **client-side only** and completely invisible to other players:

| Command | Description |
|---|---|
| `/ghostcoords` *(or `/killinfo`)* | Privately displays your last death location, dimension, cause, nearest Waystone (if installed), and interactive buttons. |
| `/ghostcoords copy` | Copies your last death coordinates (`X Y Z`) directly to your clipboard. |
| `/ghostcoords clear` | Clears your saved death locations. |
| `/ghostcoords config` | Opens the GhostCoords settings screen. |
| `/ghostcoords help` | Shows the command help menu. |

**Aliases:** `/killinfo`, `/deathcoords`, `/deathinfo`, `/lastdeath` (all support `copy`, `clear`, `config`, and `help`).

---

## 📥 Installation

1. Download the mod from **CurseForge** or **Modrinth**.
2. Install **Minecraft 26.4 or 26.4.1** with **Fabric Loader (`>=0.20.1`)** and **Fabric API**.
3. Drop `ghostcoords-1.1.0+26.4.1.jar` into your `.minecraft/mods` folder.
4. Launch the game and play!

---

## 🛠️ Building from Source

Requires **Java 25**.

```bash
./gradlew build
```

The compiled mod jar will be generated in `build/libs/ghostcoords-1.1.0+26.4.1.jar`.

---

## 📄 License

Licensed under the [MIT License](LICENSE).
