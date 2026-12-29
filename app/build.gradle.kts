import com.android.build.api.artifact.SingleArtifact

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

// What .github/release-apk.sh sets. Any other build is version `dev`, and its
// release APK is unsigned.
val releaseVersionName = providers.environmentVariable("WALKTATORSHIP_VERSION_NAME")
val releaseVersionCode = providers.environmentVariable("WALKTATORSHIP_VERSION_CODE")
val keystore = providers.environmentVariable("WALKTATORSHIP_KEYSTORE")
val keystorePassword = providers.environmentVariable("WALKTATORSHIP_KEYSTORE_PASSWORD")

android {
    namespace = "app.dnbg.walktatorship"
    compileSdk {
        version = release(37) { minorApiLevel = 2 }
    }
    defaultConfig {
        // Android ties updates to the id: with a new one it is another app,
        // which starts without the old one's data.
        applicationId = "app.dnbg.walktatorship"
        minSdk = 31
        targetSdk = 37
        versionCode = releaseVersionCode.map(String::toInt).getOrElse(1)
        versionName = releaseVersionName.getOrElse("dev")
    }
    signingConfigs {
        if (keystore.isPresent) {
            create("release") {
                storeFile = file(keystore.get())
                storePassword = keystorePassword.get()
                keyAlias = "walktatorship"
                keyPassword = keystorePassword.get()
            }
        }
    }
    buildTypes {
        debug {
            // Installs beside a released app, whose signature differs.
            applicationIdSuffix = ".debug"
        }
        release {
            signingConfig = signingConfigs.findByName("release")
        }
    }
    buildFeatures {
        compose = true
    }
    testOptions {
        unitTests {
            isIncludeAndroidResources = true
        }
    }
}

// The manifests of the built apps, with what libraries add to them, for the test
// of the promise that the app can't use the internet.
val builtManifests = objects.fileCollection()

androidComponents {
    onVariants { builtManifests.from(it.artifacts.get(SingleArtifact.MERGED_MANIFEST)) }
}

tasks.withType<Test>().configureEach {
    // A local, as the configuration cache can't keep a reference to the script.
    val manifests = builtManifests
    inputs.files(manifests).withPropertyName("builtManifests").withPathSensitivity(PathSensitivity.RELATIVE)
    jvmArgumentProviders.add(
        CommandLineArgumentProvider { listOf("-DbuiltManifests=${manifests.asPath}") },
    )
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2026.12.00"))
    implementation("androidx.activity:activity-compose:1.13.1")
    implementation("androidx.compose.material3:material3")

    testImplementation(platform("androidx.compose:compose-bom:2026.12.00"))
    testImplementation("androidx.compose.ui:ui-test-junit4")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.18.1")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
