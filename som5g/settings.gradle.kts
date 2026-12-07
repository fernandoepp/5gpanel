pluginManagement {
  repositories {
    google()
    mavenCentral()
    gradlePluginPortal()
  }
}

dependencyResolutionManagement {
  repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
  repositories {
    google()
    mavenCentral()
    // RootEncoder (emissor RTSP/SRT) només es publica a JitPack
    maven("https://jitpack.io")
  }
}

rootProject.name = "SOM5G"
include(":app")
