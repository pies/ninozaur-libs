# ninozaur-libs

Code shared by the Ninozaur Android apps (Clever Audiobooks, Clever Podcasts). Each app includes
this build, checked out next to it:

```kotlin
// settings.gradle.kts
includeBuild("../ninozaur-libs")
// a module's dependencies
implementation("pl.ninozaur.libs:sound")
```

Gradle builds the library with the app, so a change here reaches both apps at once. Build and
check both apps after changing anything. Keep the Android Gradle Plugin and Kotlin versions in
`gradle/libs.versions.toml` the same as the apps'.

## Modules

- `sound` (Kotlin Multiplatform; Android, iOS): `AudioEffects`, the speech/louder/even-volume
  processing on DynamicsProcessing; `SoundLevels`; `smartRewindMs`.

- `media` (Android): Android Auto and the system's media controls. `CarSession`: the car's own
  session beside the phone's (who gets it, the stand-in controller that gives the car its buttons,
  no previous/next, headset and steering-wheel keys as skips); `PauseOnStopPlayer`; `CarButtons`:
  skips, and clear speech, louder and speed buttons with an icon for each state (the icons are here);
  `ReadOnlyFileProvider`, the base of the apps' artwork providers.

What stays in the apps: the names of the options, levels and buttons (Audiobooks is translated,
Podcasts not yet), how a sound is saved, what the car lists, and everything else.

The car icons (`ic_car_*`) are made by `tools/car_icons.py` from Roboto Bold (SIL Open Font Licence;
the font is not kept here): every icon fits the same box, so the car's buttons look one size. Speed is a
dial over the number, louder a speaker over "+N"; the neutral states (1.0, +0) are grey, clear speech
off is outlined bars. Change
the script and run it again rather than editing the drawables.

Test: `./gradlew :sound:allTests :media:assemble`, then build both apps. To see what Android Auto
sees, Clever Podcasts' `CarBrowserCheck` browses either app's service (argument `service=`).

To see the car's screen itself: install the Desktop Head Unit (`sdkmanager "extras;google;auto"`), on
the phone turn on Android Auto's developer mode (tap its version ten times) and choose ⋮ → Start head
unit server, then `adb forward tcp:5277 tcp:5277` and run `extras/google/auto/desktop-head-unit`. On
Linux it needs `libc++.so.1` and `libc++abi.so.1`, which the NDK has: set `LD_LIBRARY_PATH` to
`ndk/<version>/toolchains/llvm/prebuilt/linux-x86_64/lib`.

## Licence

MIT, see `LICENSE`.
