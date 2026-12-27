plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
}

// The permanent signing key comes from GitHub secrets; it is never stored in this repo.
val signingKey: String? = System.getenv("SIGNING_KEY_FILE")

android {
    namespace = "com.example.ledger"
    compileSdk = 35

    defaultConfig {
        // Not com.example.ledger: early builds used that id with throwaway keys and cannot be updated.
        applicationId = "com.nanohisab.app"
        minSdk = 26
        targetSdk = 35
        // Must go up with every build, or Android refuses the update.
        versionCode = System.getenv("GITHUB_RUN_NUMBER")?.toIntOrNull() ?: 1
        versionName = "1.2"
    }

    signingConfigs {
        if (signingKey != null) {
            create("permanent") {
                storeFile = file(signingKey)
                storePassword = System.getenv("SIGNING_PASSWORD")
                keyAlias = "hisab"
                keyPassword = System.getenv("SIGNING_PASSWORD")
                storeType = "PKCS12"
            }
        }
    }
    buildTypes {
        debug { if (signingKey != null) signingConfig = signingConfigs.getByName("permanent") }
        release { isMinifyEnabled = false }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { compose = true }
    testOptions { unitTests.isIncludeAndroidResources = true }
}

// The Android system files used by the database test. Gradle downloads (and caches) them,
// because Robolectric's own downloader is unreliable on build servers. Must match its version.
val robolectricAndroid: Configuration by configurations.creating { isTransitive = false }
val robolectricFiles = tasks.register<Copy>("robolectricFiles") {
    from(robolectricAndroid)
    into(layout.buildDirectory.dir("robolectric"))
}
tasks.withType<Test>().configureEach {
    dependsOn(robolectricFiles)
    systemProperty("robolectric.offline", "true")
    systemProperty("robolectric.dependency.dir", layout.buildDirectory.dir("robolectric").get().asFile.path)
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-core")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("androidx.navigation:navigation-compose:2.8.5")
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.14.1")
    robolectricAndroid("org.robolectric:android-all-instrumented:14-robolectric-10818077-i7")
    testImplementation("org.json:json:20240303")
}
