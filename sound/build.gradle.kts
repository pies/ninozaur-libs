plugins {
  alias(libs.plugins.kotlin.multiplatform)
  alias(libs.plugins.android.kmp.library)
}

kotlin {
  jvmToolchain(21)

  android {
    namespace = "pl.ninozaur.libs.sound"
    compileSdk { version = release(37) } // the lowest the apps use (Audiobooks: 37, Podcasts: 37.2)
    minSdk = 26
    withHostTest {}
  }

  // For Clever Podcasts' iOS app later; iOS builds need a Mac, on Linux Gradle skips these.
  iosArm64()
  iosSimulatorArm64()

  sourceSets {
    commonTest.dependencies {
      implementation(libs.kotlin.test)
    }
  }
}
