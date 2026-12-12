plugins {
  alias(libs.plugins.kotlin.multiplatform)
  alias(libs.plugins.android.kmp.library)
}

// Android only: the media session, Android Auto and the system's media controls.
kotlin {
  jvmToolchain(21)

  android {
    namespace = "pl.ninozaur.libs.media"
    compileSdk { version = release(37) } // the lowest the apps use
    minSdk = 26
    androidResources { enable = true } // the car's button icons
  }

  sourceSets {
    androidMain.dependencies {
      api(libs.media3.session) // its types are in this module's API
    }
  }
}
