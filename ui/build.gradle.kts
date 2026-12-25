plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.maven.publish)
    alias(libs.plugins.metalava)
}

android {
    namespace = "app.kit.ui"
    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }

    defaultConfig {
        minSdk = 26
    }

    buildFeatures {
        compose = true
    }

    testOptions {
        unitTests {
            isIncludeAndroidResources = true
            all {
                it.systemProperty("robolectric.graphicsMode", "NATIVE")
                val record = providers.gradleProperty("roborazzi.test.record").getOrElse("false")
                it.systemProperty("roborazzi.test.record", record)
                it.systemProperty("roborazzi.test.verify", (record != "true").toString())
            }
        }
    }
}

dependencies {
    api(project(":theme"))
    implementation(libs.androidx.core)
    implementation(libs.androidx.navigation3.ui)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.navigationevent.compose)

    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(libs.roborazzi)
    testImplementation(libs.androidx.activity.compose)
    testImplementation(libs.androidx.navigation3.runtime)
    testImplementation(libs.androidx.compose.ui.test.junit4)
    testImplementation(libs.androidx.compose.ui.test.manifest)
}
