# Phigros++ Installer

![Phigros++ Installer, which turns the Phigros on your phone into Phigros++](assets/banner.webp)

The Android app that turns the Phigros you installed from the Play Store into
[Phigros++](https://github.com/ggmolly/PhigrosPlusPlus), a modded copy that lives next to the game. No game files are
downloaded: it patches the ones already on your phone.

## Installing Phigros++

1. Install Phigros from the Play Store.
2. Download `phigrospp-installer.apk` from the [latest release](https://github.com/ggmolly/PhigrosPlusPlus-Installer/releases/latest)
   and open it (allow your browser or file manager to install apps when Android asks).
3. Tap **Install Phigros++**. The installer fetches the latest Phigros++ and checks it against the release key, patches
   the game and installs it.

Phigros++ updates itself from inside the game. When the game updates, or Phigros++ needs a new app, open the installer
again and tap **Update**: your Phigros++ data is kept. Pull the screen down to check for a new release.

**Stable** installs the latest release, **Beta** the newest one, beta or not, to try what's coming first. The game
opens the installer on the channel picked in its Updates channel setting. Going back to Stable from a beta installs
the stable release again.

The **Details** box lists your device, the game's files and each step: include a screenshot of it when reporting a
problem.

Phigros++ is an unofficial mod, not affiliated with or endorsed by Pigeon Games.

## How it works

- `src/Release.java` reads the channel's latest Phigros++ release's manifest (`phigrospp.installer`, signed by the key in
  `release.pub`, checked by `src/Ed25519.java`) and downloads the files it names: `libphigrospp.so` and Discord's SDK
  (its library and classes, for Phigros++'s Discord status).
- `src/Apk.java`, `src/Elf.java` and `src/Badge.java` rewrite each split of the installed game: another package name, the
  game's `libmain.so` loading `libphigrospp.so`, Discord's SDK next to it, the Phigros++ label and a ++ on the icon.
  Every other file is copied byte for byte.
- `src/Signer.java` signs the splits with a key made on the phone, `src/MainActivity.java` installs them together.

## Building

With [Nix](https://nixos.org) (or direnv): `nix-shell --run "make release-patch"` builds `out/phigrospp-installer.apk`
with the latest release's patch, `make` with the one built in `../mod`. `make install` puts it on the phone plugged in
over adb.

Releases are built by GitHub Actions from a `v*` tag matching `android:versionName`, signed with the installer's key.

## License

AGPL-3.0-or-later, see `LICENSE`. The app is set in Saira (`fonts/Saira.ttf`, the letters it needs), under the OFL:
see `LICENSES/Saira-OFL.txt`.
