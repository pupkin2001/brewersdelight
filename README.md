<img src="/src/main/resources/assets/brewersdelight/textures/logo.png" width="100%">

# Welcome to the Brewer's Delight repository.

**Brewer's Delight** is an add-on for **[Brewin' and Chewin'](https://github.com/Monad-Modding/BrewinAndChewin)** that adds new drinks. Requires **[Farmer's Delight](https://github.com/vectorwing/FarmersDelight)**.

### About versions and dependencies

Brewer's Delight only supports Forge and NeoForge. Support for Fabric or Quilt is not planned.
<table>
  <tr>
    <th width="10%">Minecraft</th>
    <th width="20%">Brewer's Delight</th>
    <th width="70%">Brewin' and Chewin'</th>
  </tr>
  <tr>
    <td>1.21.1</td>
    <td>v0.8.0 and later</td>
    <td rowspan="2">Use the original Brewin' and Chewin' mod, version 4.5.0 or later. Releases are available on <a href="https://modrinth.com/mod/brewin-and-chewin">Modrinth</a> and <a href="https://www.curseforge.com/minecraft/mc-mods/brewin-and-chewin">CurseForge</a> or can be built from the source code in the <a href="https://github.com/Monad-Modding/BrewinAndChewin">GitHub repository</a>.</td>
  </tr>
  <tr>
    <td rowspan="2">1.20.1</td>
    <td>v0.7.0-a1 and later</td>
  </tr>
  <tr>
    <td>v0.5.0-v0.6.2</td>
    <td>These versions were made to work with <a href="https://github.com/wiidotmom/BrewinAndChewin">this fork by wiidotmom</a>, and will not work with the original. You can, however, use any <a href="https://github.com/Umpaz/BrewinAndChewin/forks?include=active&page=1&period=&sort_by=last_updated">fork of the original Github repository updated to 1.20.1</a>.</td>
  </tr>
  <tr>
    <td>1.19.2</td>
    <td>Unsupported</td>
    <td rowspan="2">Use the original Brewin' and Chewin' mod. Releases are available on <a href="https://modrinth.com/mod/brewin-and-chewin">Modrinth</a> and <a href="https://www.curseforge.com/minecraft/mc-mods/brewin-and-chewin">CurseForge</a> or can be built from the source code in the <a href="https://github.com/Umpaz/BrewinAndChewin">GitHub repository</a>.</td>
  </tr>
  <tr>
    <td>1.18.2</td>
    <td>v0.5.1 and earlier</td>
  </tr>
</table>

### Building from source

`stable` branch contains every currently supported Minecraft version, using [Stonecutter](https://stonecutter.kikugie.dev/).
`src/` is shared, with `//?` and `//~` comments where versions differ. `versions/<version>/` has dependency versions, generated data and resources unique to each version.

- `./gradlew build` builds every version into `versions/<version>/build/libs/`
- `./gradlew runData` generates data for every version
- `./gradlew :1.20.1:runClient` runs `runClient` task for `1.20.1` version

Gradle runs on Java 25.

### Contributing

- `./gradlew "Set active project to 1.20.1"` rewrites `src/` for another version
- `./gradlew "Reset active project"` restores `src/` to the default version, run it before committing

Shared resources use 1.21 folder names, `build.gradle` moves them for 1.20.1.

### Legal

Licensed under the [MIT License](LICENSE.md).

### Acknowledgments

Parts of the code, as well as some palettes and texture shapes were used or inspired by both required modifications to
better match them functionally and visually.
All modification material has been used in accordance with the MIT licence requirements, which are applicable to both
required modifications. See [third-party notices](THIRD_PARTY_NOTICES.md) for their licenses.
