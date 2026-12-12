plugins {
  alias(libs.plugins.android.kmp.library) apply false
  alias(libs.plugins.kotlin.multiplatform) apply false
}

// The apps depend on "pl.ninozaur.libs:<module>"; includeBuild("../ninozaur-libs") puts these projects in their place.
subprojects {
  group = "pl.ninozaur.libs"
}
