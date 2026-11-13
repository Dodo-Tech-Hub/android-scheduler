plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
}

android {
    namespace = "io.github.dodotechhub.androidscheduler"
    compileSdk = 36

    defaultConfig {
        applicationId = "io.github.dodotechhub.androidscheduler"
        minSdk = 26
        // Deliberately 28: keeps legacy APIs such as WifiManager.setWifiEnabled. Do not raise.
        targetSdk = 28
        versionCode = 1
        versionName = "0.1.0"
    }

    // Release signing comes from environment variables only; a release build without them fails.
    signingConfigs.create("release") {
        val keyEnv = listOf("ANDROID_KEYSTORE_PATH", "ANDROID_KEYSTORE_PASSWORD", "ANDROID_KEY_ALIAS", "ANDROID_KEY_PASSWORD")
            .associateWith { System.getenv(it) }
        if (keyEnv.values.all { !it.isNullOrEmpty() }) {
            storeFile = file(keyEnv.getValue("ANDROID_KEYSTORE_PATH")!!)
            storePassword = keyEnv["ANDROID_KEYSTORE_PASSWORD"]
            keyAlias = keyEnv["ANDROID_KEY_ALIAS"]
            keyPassword = keyEnv["ANDROID_KEY_PASSWORD"]
        }
    }
    buildTypes.getByName("release").signingConfig = signingConfigs.getByName("release")

    buildFeatures { compose = true }

    lint { abortOnError = false }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    testOptions.unitTests.isIncludeAndroidResources = true
    kotlin { compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) } }
}

// Unit tests run on debug only: Compose UI tests need the test activity from ui-test-manifest, which is debug-only so it never ships in release.
androidComponents {
    beforeVariants(selector().withBuildType("release")) {
        it.hostTests.getValue(com.android.build.api.variant.HostTestBuilder.UNIT_TEST_TYPE).enable = false
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2025.06.00"))
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.core:core-ktx:1.16.0")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.8.1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2")

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.10.2")
    testImplementation("org.robolectric:robolectric:4.14.1")
    testImplementation(platform("androidx.compose:compose-bom:2025.06.00"))
    testImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}

// Fail assembleRelease/bundleRelease when signing variables are missing instead of shipping an unsigned APK.
tasks.configureEach {
    if (name == "assembleRelease" || name == "bundleRelease" || name == "packageRelease") {
        doFirst {
            val missing = listOf("ANDROID_KEYSTORE_PATH", "ANDROID_KEYSTORE_PASSWORD", "ANDROID_KEY_ALIAS", "ANDROID_KEY_PASSWORD")
                .filter { System.getenv(it).isNullOrEmpty() }
            check(missing.isEmpty()) { "Release signing variables missing: $missing" }
        }
    }
}
