<div align="center">

<img src="assets/banner.webp" alt="Phigros++ Installer" width="100%">

**Turns the Phigros installed from the Play Store into [Phigros++](https://github.com/ggmolly/PhigrosPlusPlus), on the phone.**

[![Release](https://img.shields.io/github/v/release/ggmolly/PhigrosPlusPlus-Installer?color=8e6ff7)](https://github.com/ggmolly/PhigrosPlusPlus-Installer/releases/latest)
[![phigros.tools](https://img.shields.io/website?url=https%3A%2F%2Fphigros.tools&label=phigros.tools)](https://phigros.tools)
[![Discord](https://img.shields.io/discord/1571608099385770104?label=Discord&logo=discord&logoColor=white&color=5865f2)](https://discord.gg/SY377cGuAn)
[![License](https://img.shields.io/github/license/ggmolly/PhigrosPlusPlus-Installer)](LICENSE)

[Install](https://github.com/ggmolly/PhigrosPlusPlus-Installer/releases/latest) · [Phigros++](https://github.com/ggmolly/PhigrosPlusPlus) · [Docs](https://docs.phigros.tools) · [iOS](https://github.com/ggmolly/PhigrosPlusPlus-Installer-iOS) · [Discord](https://discord.gg/SY377cGuAn)

</div>

<table>
  <tr>
    <td><img src="assets/installer.webp" alt="The installer, with an update of Phigros++ to install"></td>
    <td><img src="https://raw.githubusercontent.com/ggmolly/PhigrosPlusPlus/HEAD/assets/hud.webp" alt="A song in Phigros++"></td>
  </tr>
</table>

## Features

- **Next to the game**: Phigros++ is an app of its own, made from the Phigros on the phone. The game and its save stay as they are.
- **No root and no game files to download**: everything it patches is already there.
- **Always the latest**: it fetches the newest Phigros++, checks it against the release key, and carries one for when GitHub can't be reached.
- **Stable or Beta**, to stay on finished releases or try what's coming first, and go back.
- **Updates that keep your data**, when the game changes or Phigros++ needs a new app. The rest updates from inside the game.

## Install

You need Phigros from the Play Store, on Android 7 or later.

Download `phigrospp-installer.apk` from the [latest release](https://github.com/ggmolly/PhigrosPlusPlus-Installer/releases/latest)
and open it, allowing your browser or file manager to install apps when Android asks. Then tap **Install Phigros++**.

When something goes wrong, send a screenshot of the **Details** box with your report: it lists the device, the game's
files and each step.

On a jailbroken iPhone or iPad, use [the iOS installer](https://github.com/ggmolly/PhigrosPlusPlus-Installer-iOS).

## Build

The tools come from `shell.nix` (with direnv, or `nix-shell`):

```sh
make release-patch   # the installer, with the latest Phigros++ release
make                 # the same, with the Phigros++ built in ../mod
make install         # puts the one of make on the device plugged in
```

It goes in `out/`. GitHub Actions builds the releases from a `v*` tag matching `android:versionName`, signed with the
installer's key.

## Layout

- `src/Release.java` finds the release, and checks its signature with `release.pub` and `src/Ed25519.java`.
- `src/Apk.java` rewrites the game's APKs to load Phigros++ under another package name, with `src/Elf.java`, `src/Zip.java`
  and `src/Badge.java`, which draws the ++ on the icon.
- `src/Signer.java` signs them with a key made on the phone.
- `src/MainActivity.java` is the app's screen, and installs them. `src/Fog.java`, `src/Slant.java` and `src/Bar.java` draw it.

## License

Released under the [AGPL-3.0](LICENSE). The Saira font keeps its own license, in [`LICENSES/`](LICENSES). Phigros++ is an
unofficial fan project, not affiliated with Pigeon Games.
