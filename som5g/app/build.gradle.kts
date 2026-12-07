plugins {
  alias(libs.plugins.android.application)
}

android {
  namespace = "com.som5g"
  compileSdk = 36

  defaultConfig {
    applicationId = "com.som5g"
    minSdk = 26
    targetSdk = 36
    versionCode = 6
    versionName = "0.5.0"
  }

  buildTypes {
    release {
      isMinifyEnabled = false
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
    }
  }

  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
  }
}

kotlin {
  jvmToolchain(17)
}

dependencies {
  implementation(libs.androidx.appcompat)
  implementation(libs.rootencoder.library)
  implementation(libs.rtspserver)
  implementation(libs.media3.exoplayer)
  implementation(libs.media3.exoplayer.rtsp)
  implementation(libs.media3.ui)
  testImplementation(libs.junit)
}
