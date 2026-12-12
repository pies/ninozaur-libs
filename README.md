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

What stays in the apps: the names of the options and levels (Audiobooks is translated, Podcasts
not yet), how a sound is saved, and everything else.

Test: `./gradlew :sound:allTests`

## Licence

MIT, see `LICENSE`.
