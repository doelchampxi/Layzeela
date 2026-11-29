# Layzee Launcher

A personal Android launcher with a One UI feel: a full-screen app drawer,
per-profile folders, and a custom app order that alphabetical sorting never
erases.

## Features

- **Two drawer styles** — classic vertical scrolling or a horizontal paged
  drawer (the default on fresh installs)
- **Per-profile folders** — drawer folders are kept separate for the Personal
  and Work profiles
- **Custom app order** — arrange drawer apps manually from Settings;
  switching back to alphabetical order keeps the custom arrangement saved
- **One UI-style profile tabs** — Personal / Work text tabs at the bottom of
  the drawer (top position available), with an option to turn off
  swipe-to-switch-profile so profiles change only by tapping the tab
- **One UI defaults** — Sammy (One UI) icon and folder shape, black drawer
  background at 90% opacity, 3 × 3 folder previews
- **Clean home screen by default** — a three-slot dock (Phone, Camera,
  Messages), no home-screen search bar, and new apps are not added to the
  home screen automatically
- **Dedicated folder icon color** — the closed folder icon background has
  its own color and opacity settings, separate from the opened folder, and
  changes apply immediately

## Based on Lawnchair

Layzee Launcher is a modified fork of [Lawnchair](https://github.com/LawnchairLauncher/lawnchair)
(16-dev, itself based on Launcher3 from Android 16), imported at upstream
commit `06e326f` and then adapted. It is a personal project maintained by
Abdul Kamsi and is not affiliated with the Lawnchair team.

## Building

Requires JDK 21 and a recent Android SDK.

```sh
git clone --recurse-submodules https://github.com/doelchampxi/LayzeeLauncher.git
cd LayzeeLauncher
./gradlew assembleLawnWithQuickstepLayzeeDebug
```

The debug APK is written to
`build/outputs/apk/lawnWithQuickstepLayzee/debug/`.

## License

GNU General Public License v3.0 — see [LICENSE](LICENSE). All upstream
copyright and license notices are preserved; see [NOTICE](NOTICE).
