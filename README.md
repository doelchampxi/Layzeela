![Layzeela](banner.png)

# Layzeela

Layzeela is a personal Android launcher, forked from
[Lawnchair](https://github.com/LawnchairLauncher/lawnchair) (16-dev) and
reworked for one purpose: to feel as close to Samsung One UI as possible,
while keeping the two things One UI Home itself does not let me do —
customizing icons for work-profile apps, and renaming apps in the app
drawer.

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

## What is different from Lawnchair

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

<p>
  <a href="fastlane/metadata/android/en-US/images/phoneScreenshots/01-home.jpg"><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/01-home.jpg" width="180" alt="Home screen"></a>
  <a href="fastlane/metadata/android/en-US/images/phoneScreenshots/02-drawer.jpg"><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/02-drawer.jpg" width="180" alt="App drawer"></a>
  <a href="fastlane/metadata/android/en-US/images/phoneScreenshots/03-app-drawer-settings.jpg"><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/03-app-drawer-settings.jpg" width="180" alt="App drawer settings"></a>
  <a href="fastlane/metadata/android/en-US/images/phoneScreenshots/04-general-settings.jpg"><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/04-general-settings.jpg" width="180" alt="General settings"></a>
</p>

## Based on Lawnchair

Layzeela is a modified fork of
[Lawnchair](https://github.com/LawnchairLauncher/lawnchair) (16-dev,
itself based on Launcher3 from Android 16), imported at upstream
commit `06e326f` and then adapted. It is maintained by Abdul Kamsi
and is not affiliated with the Lawnchair team.

## Building

Requires JDK 21 and a recent Android SDK.

```sh
git clone --recurse-submodules https://github.com/doelchampxi/Layzeela.git
cd Layzeela
./gradlew assembleLawnWithQuickstepLayzeeDebug
```

The debug APK is written to
`build/outputs/apk/lawnWithQuickstepLayzee/debug/`.

## License

GNU General Public License v3.0 — see [LICENSE](LICENSE). All upstream
copyright and license notices are preserved; see [NOTICE](NOTICE).
