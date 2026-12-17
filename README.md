<p align="center">
  <img src="fastlane/metadata/android/en-US/images/icon.png" width="120" alt="Layzeela icon">
</p>

<h1 align="center">Layzeela</h1>

<p align="center">
  A personal Android launcher, forked from Lawnchair and reworked<br>
  to feel as close to Samsung One UI as possible.
</p>

<p align="center">
  <a href="https://github.com/doelchampxi/Layzeela/releases"><img src="https://img.shields.io/github/v/release/doelchampxi/Layzeela" alt="Latest release"></a>
  <a href="https://www.gnu.org/licenses/gpl-3.0"><img src="https://img.shields.io/badge/License-GPL_v3-blue.svg" alt="License: GPL v3"></a>
  <a href="https://github.com/doelchampxi/Layzeela/actions/workflows/ci.yml"><img src="https://github.com/doelchampxi/Layzeela/actions/workflows/ci.yml/badge.svg" alt="Build status"></a>
  <a href="https://github.com/doelchampxi/Layzeela/releases"><img src="https://img.shields.io/github/downloads/doelchampxi/Layzeela/total.svg?label=GitHub%20Downloads&logo=github" alt="GitHub Downloads"></a>
</p>

<p align="center">
  <img src="banner.png" alt="Layzeela" width="100%">
</p>

<p align="center">
  <a href="#download">Download</a> &bull;
  <a href="#features">Features</a> &bull;
  <a href="#screenshots">Screenshots</a> &bull;
  <a href="#why-this-exists">Why this exists</a> &bull;
  <a href="#privacy">Privacy</a> &bull;
  <a href="#verify-the-apk">Verify the APK</a> &bull;
  <a href="#build-from-source">Build from source</a> &bull;
  <a href="#license">License</a>
</p>

## Download

<p align="center">
  <a href="https://github.com/doelchampxi/Layzeela/releases"><picture><img alt="Get it on GitHub" src="docs/assets/badge-github-v2.webp" height="60"></picture></a>
  <a href="https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/doelchampxi/Layzeela"><picture><img alt="Get it on Obtainium" src="docs/assets/badge-obtainium-v2.webp" height="60"></picture></a>
  <a href="https://doelchampxi.github.io/layzee-fdroid/repo"><picture><img alt="Get it on my F-Droid repo" src="https://raw.githubusercontent.com/doelchampxi/layzee-fdroid/main/assets/f-repo-crop.png" height="60"></picture></a>
</p>

The signed APK is published on GitHub Releases and in the [Layzee F-Droid repository](https://doelchampxi.github.io/layzee-fdroid/repo), which any F-Droid client can add for automatic updates. Layzeela can also be tracked with [Obtainium](https://github.com/ImranR98/Obtainium) straight from the Releases page, so new versions are picked up automatically.

## Features

What is different from Lawnchair:

- **Horizontal paged app drawer** — pages you swipe sideways, like
  One UI, instead of one long vertical scroll. It is the default on
  fresh installs; the classic vertical drawer is still available.
- **Per-profile drawer folders** — folders belong to a profile, so the
  Personal and Work drawers each keep their own folders.
- **Custom app order** — arrange drawer apps manually from Settings.
  Switching back to alphabetical sorting does not erase the saved
  arrangement.
- **One UI-style profile tabs** — Personal / Work as plain text tabs at
  the bottom of the drawer, with an optional top position, and an
  option to switch profiles only by tapping a tab instead of swiping.
- **Drawer colors that follow the theme** — in dark mode the drawer
  background stays black (90% opacity); in light mode it turns white,
  and app labels, tabs, status bar icons, and the search bar adjust so
  everything stays readable either way. A dedicated setting can also
  force the search bar light or dark.
- **Fixes upstream does not have** — folder previews refresh
  immediately when an app's icon is changed (no profile-tab round
  trip), and the icon cache rebuilds itself when the active icon pack
  is updated, so newly themed apps show up without manual tricks.
- **One UI defaults** — Sammy (One UI) icon and folder shapes, 3 × 3
  folder previews with their own background color and opacity
  settings, a clean home screen with a three-slot dock (Phone, Camera,
  Messages), no home-screen search bar, and new apps are not added to
  the home screen automatically.
- **De-branded** — upstream Lawnchair branding, the At a Glance
  widget, and several upstream extras are removed. What remains is
  credited below, as the license requires.

## Screenshots

<p align="center">
  <a href="fastlane/metadata/android/en-US/images/phoneScreenshots/01-home.png"><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/01-home.png" width="180" alt="A quieter home screen"></a>
  <a href="fastlane/metadata/android/en-US/images/phoneScreenshots/02-drawer-profiles.png"><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/02-drawer-profiles.png" width="180" alt="Personal and work profiles in the drawer"></a>
  <a href="fastlane/metadata/android/en-US/images/phoneScreenshots/03-icons.png"><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/03-icons.png" width="180" alt="Icon pack support"></a>
  <br>
  <a href="fastlane/metadata/android/en-US/images/phoneScreenshots/04-settings.png"><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/04-settings.png" width="180" alt="Fonts, icon shapes and folder previews"></a>
  <a href="fastlane/metadata/android/en-US/images/phoneScreenshots/05-home-light.png"><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/05-home-light.png" width="180" alt="Light theme"></a>
  <a href="fastlane/metadata/android/en-US/images/phoneScreenshots/06-no-ads.png"><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/06-no-ads.png" width="180" alt="No ads, no trackers"></a>
</p>

## Why this exists

On a Samsung phone, per-app icon customization lives in Theme Park, and
Theme Park works per package: apps that exist only in the work profile
never appear in its list, and the work copy of an app always shares the
personal copy's icon. There is also no way to rename an app in the
drawer. I use a work profile every day, so both limits were daily
annoyances.

Layzeela removes them. Every app — Personal or Work — can get its own
custom icon and its own name in the drawer, on top of a drawer that
behaves like the One UI one I was already used to.

This is a personal project, built for my own phone and my own habits.
It is published in case it is useful to someone else; there is no
support, roadmap, or feature promise attached to it.

## Privacy

Your home screen layout, folders, custom icons and settings stay on your device. Layzeela has no accounts, and it ships no analytics or advertising of its own. As a launcher it can see the apps installed on your phone, which it needs in order to show them in the drawer.

## Verify the APK

- Package name: `app.layzee.launcher`
- SHA-256 of the signing certificate:

```text
54:51:E3:A3:16:10:13:8B:50:53:F1:06:41:95:5B:87:
C7:54:F3:92:98:D6:B2:3A:72:67:02:86:A4:1D:D2:BB
```

Every official Layzee app (Layzeefin, Layzeela, Layzeecon, Layzeemon) is signed with this same family certificate.

## Build from source

Requires JDK 21 and a recent Android SDK.

```sh
git clone --recurse-submodules https://github.com/doelchampxi/Layzeela.git
cd Layzeela
./gradlew assembleLawnWithQuickstepLayzeeDebug
```

The debug APK is written to
`build/outputs/apk/lawnWithQuickstepLayzee/debug/`.

## Tech stack

- Kotlin and Java, based on Launcher3 from Android 16
- Forked from Lawnchair 16-dev, imported at upstream commit `06e326f` and then adapted

## Contributing

Bug reports are welcome in the Issues tab. Pull requests are reviewed one at a time.

## Based on Lawnchair

Layzeela is a modified fork of
[Lawnchair](https://github.com/LawnchairLauncher/lawnchair) (16-dev,
itself based on Launcher3 from Android 16), imported at upstream
commit `06e326f` and then adapted. It is maintained by Abdul Kamsi
and is not affiliated with the Lawnchair team.

## License

GNU General Public License v3.0 — see [LICENSE](LICENSE). All upstream
copyright and license notices are preserved; see [NOTICE](NOTICE).
