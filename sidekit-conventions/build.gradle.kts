plugins {
    id("com.android.library")
    id("sidekit.publish")
}

// Deliberately not `sidekit.android.library`: that convention applies the Compose compiler,
// which requires a Compose runtime on the class path. The kit is plain Kotlin source scanning
// and must stay free of Android and Compose, so an app's convention tests never pay for UI.
android {
    namespace = "hrln.interactive.sidekit.conventions"

    compileSdk {
        version = release(37)
    }

    defaultConfig {
        minSdk = 28
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

sidekitPublish {
    artifactId.set("sidekit-conventions")
    description.set("Source-scanning rules that turn the written Sidekit design contract into checks any app can run")
}

dependencies {
    testImplementation(libs.junit)
}
