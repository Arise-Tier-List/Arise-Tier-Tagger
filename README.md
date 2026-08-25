# ⚔️ Arise Tier Tagger

<p align="center">
  <b>Competitive Minecraft Tier & Subtier Display for Arise</b><br>
  <i>Fast. Clean. Built for competitive players.</i>
</p>

---

## ✨ Features

- 🏆 **Tier List support**
- 🔹 **Subtier support**
- 🎮 Multiple competitive gamemodes
- 🔍 **IGN-based player lookup** — works with cracked/offline players
- 🌎 Region-aware player data
- ⌨️ Quick keybind for switching gamemodes
- 🖥️ Clean in-game tier display
- ⚙️ Toggle **Tier List** and **Subtiers** independently
- 🧩 Fabric + Ukulib integration
- 🚀 Designed for the **Arise** network

## 🎮 Supported Tier List Gamemodes

| Gamemode | |
|---|---|
| 💎 Crystal | `CRYSTAL` |
| ⚔️ Sword | `SWORD` |
| 🏹 UHC | `UHC` |
| 🧪 Pot | `POT` |
| ☠️ NethPot | `NETHPOT` |
| 🟩 SMP | `SMP` |
| 🪓 Axe | `AXE` |
| 🔨 Mace | `MACE` |

## 🔹 Subtiers

The project also supports separate subtier categories. These can be enabled/disabled independently from the main tier list.

## 📦 Installation

### Requirements

- Minecraft version matching the branch you are using
- Fabric Loader
- Fabric API
- **Ukulib**
- Arise Tier Tagger

Download the release/source for your Minecraft version and place the compiled `.jar` in your Fabric `mods` folder.

> ⚠️ Do not mix a mod build with a different Minecraft-version branch.

## 🌐 Player Data

Arise Tier Tagger uses the player's **IGN** rather than relying on a Minecraft UUID.

This is intentional so that tier information can also work for **cracked/offline-mode players**.

## 🛠️ Building From Source

Clone the branch for your Minecraft version:

```bash
git clone -b 1.21.4 https://github.com/YOUR_USERNAME/Arise-Tier-Tagger.git
cd Arise-Tier-Tagger
```

Then build:

```bash
./gradlew build
```

On Windows:

```bat
gradlew build
```

The compiled JAR will be generated in:

```text
build/libs/
```

## 🌿 Version Branches

Each Minecraft version is maintained on its own branch:

```text
1.21.1
1.21.2
1.21.3
1.21.4
...
1.21.11
26.1
26.2
```

This keeps version-specific Minecraft/Fabric API changes isolated.

## 🤝 Contributing

Pull requests and improvements are welcome.

When contributing:

1. Work on the branch for the Minecraft version you're targeting.
2. Keep version-specific changes isolated.
3. Preserve existing license and attribution notices.
4. Test the mod before submitting a PR.

## 📜 License

Arise Tier Tagger is distributed under the **Mozilla Public License 2.0 (MPL-2.0)**.

See [`LICENSE`](LICENSE) for the project license notice and the official MPL-2.0 text reference.

The project may contain code derived from upstream software. Existing copyright, attribution, and license notices must be preserved where required by the applicable license.

## ⚠️ Disclaimer

This project is provided as-is. Minecraft, Fabric, and other third-party software referenced by this project belong to their respective owners.

**Arise Tier Tagger is not affiliated with Mojang or Microsoft.**

---

<p align="center">
  Made for <b>Arise</b> ⚔️<br>
  <sub>Competitive Minecraft, one tier at a time.</sub>
</p>
