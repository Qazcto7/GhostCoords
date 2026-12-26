# 👻 GhostCoords

**Never lose your stuff again!**  
**GhostCoords** is a lightweight, zero-overhead, 100% **client-side** Fabric mod for **Minecraft 26.4 & 26.4.1** that automatically remembers where you died and displays your exact death coordinates privately in chat—visible **only to you**.

Works seamlessly in **Singleplayer** and on **any Multiplayer server** (Vanilla, Paper, Spigot, Fabric, Realms, LAN) with zero server-side installation required.

---

## ✨ Features

- **Automatic Death Tracking:** Records your exact **X, Y, Z** coordinates, **dimension** (`Overworld`, `The Nether`, `The End`, or custom dimensions), **world/server**, **cause of death**, and **timestamp** the instant you die.
- **100% Private & Client-Side:** Commands run strictly on your client via Fabric's Client Command API. No packets are sent to the server and no other player can see your command or death location.
- **Live Distance Display:** When you are in the same world and dimension, automatically shows how many blocks away your death location is.
- **Works Everywhere:** Full support for Singleplayer and Multiplayer, tracking deaths separately per save folder and per server.
- **Fail-Safe Detection + Vanilla Recovery:** Listens to both the death screen (`DeathScreen`) and combat kill packets (`ClientboundPlayerCombatKillPacket`), covering instant respawn (`doImmediateRespawn`) as well. Also recovers vanilla Minecraft's client-side `lastDeathLocation` (Recovery Compass data) when available.
- **Interactive Chat Buttons:**
  - Click coordinates or **`[Copy to Clipboard]`** to copy `X Y Z` directly to your clipboard.
  - Click **`[Teleport /tp]`** to pre-fill a cross-dimensional `/execute in <dimension> run tp @s X Y Z` command in your chat box.
- **In-Game Settings & Mod Menu Support:** Clean native settings screen accessible via **Mod Menu** (optional) or `/ghostcoords config` to toggle auto-show on death, teleport button, cause of death, live distance, or clear saved data.
- **Zero Frame Hitch Persistence:** All config and death data saves run asynchronously on a dedicated background I/O thread with atomic file replacement (`.minecraft/config/ghostcoords.json`) and zero per-tick polling.

---

## ⌨️ Commands

All commands are **client-side only** and completely invisible to other players:

| Command | Description |
|---|---|
| `/ghostcoords` *(or `/killinfo`)* | Privately displays your last death location, distance, dimension, cause, and interactive buttons. |
| `/ghostcoords copy` | Copies your last death coordinates (`X Y Z`) directly to your clipboard. |
| `/ghostcoords clear` | Clears the saved death location for the current world/server. |
| `/ghostcoords clear all` | Clears all saved death locations across every world and server. |
| `/ghostcoords config` | Opens the GhostCoords settings screen. |
| `/ghostcoords help` | Shows the command help menu. |

**Aliases:** `/killinfo`, `/deathcoords`, `/deathinfo`, `/lastdeath` (all support `copy`, `clear`, `clear all`, `config`, and `help`).

---

## 📥 Installation

1. Download the mod from **CurseForge** or **Modrinth**.
2. Install **Minecraft 26.4 or 26.4.1** with **Fabric Loader (`>=0.20.1`)** and **Fabric API**.
3. Drop `ghostcoords-1.2.0+26.4.1.jar` into your `.minecraft/mods` folder.
4. Launch the game and play!

---

## 🛠️ Building from Source

Requires **Java 25**.

```bash
./gradlew build
```

The compiled mod jar will be generated in `build/libs/ghostcoords-1.2.0+26.4.1.jar`.

---

## 📄 License

Licensed under the [MIT License](LICENSE).
