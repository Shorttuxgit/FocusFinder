import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    id("com.google.devtools.ksp")
    id("com.jaredsburrows.license") version "0.9.91"
}


// ---------------------------------------------------------------------------
// Release signing
//
// The signing key is NEVER stored in the repository. Put its details in
// keystore.properties (see keystore.properties.example) or in the environment
// variables FOCUS_KEYSTORE_FILE / FOCUS_KEYSTORE_PASSWORD / FOCUS_KEY_ALIAS /
// FOCUS_KEY_PASSWORD (handy for CI).
// ---------------------------------------------------------------------------
val keystoreProperties = Properties().apply {
    val file = rootProject.file("keystore.properties")
    if (file.exists()) file.inputStream().use { load(it) }
}
fun signingValue(property: String, environment: String): String? =
    keystoreProperties.getProperty(property)?.takeIf { it.isNotBlank() }
        ?: System.getenv(environment)?.takeIf { it.isNotBlank() }

val releaseStoreFile = signingValue("storeFile", "FOCUS_KEYSTORE_FILE")
val releaseStorePassword = signingValue("storePassword", "FOCUS_KEYSTORE_PASSWORD")
val releaseKeyAlias = signingValue("keyAlias", "FOCUS_KEY_ALIAS")
val releaseKeyPassword = signingValue("keyPassword", "FOCUS_KEY_PASSWORD")
val releaseSigningConfigured = listOf(releaseStoreFile, releaseStorePassword, releaseKeyAlias, releaseKeyPassword)
    .all { it != null }

android {
    namespace = "io.github.shorttuxgit.focusfinder"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "io.github.shorttuxgit.focusfinder"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        if (releaseSigningConfigured) {
            create("release") {
                storeFile = rootProject.file(releaseStoreFile!!)
                storePassword = releaseStorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
            }
        }
    }

    buildTypes {
        release {
            if (releaseSigningConfigured) {
                signingConfig = signingConfigs.getByName("release")
            }
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        viewBinding = true
    }
}

licenseReport {
    generateCsvReport = false
    generateHtmlReport = false
    generateJsonReport = false
    generateJsonFullReport = true
    generateTextReport = false

    copyHtmlReportToAssets = false
    copyJsonFullReportToAssets = false
}



val copyLicencesAsset = tasks.register<Copy>("copyLicencesAsset") {
    dependsOn("licenseReleaseReport")
    from(layout.buildDirectory.file("reports/licenses/licenseReleaseReport.full.json"))
    into("src/main/assets")
    rename { "licences.json" }
}

val main_task = tasks.register("reportLicences") {
    dependsOn("copyLicencesAsset")
}

dependencies {
    implementation(libs.androidx.recyclerview)
    implementation(libs.androidx.work.runtime.ktx)
    implementation(libs.gson);
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.lifecycle.compiler)
    ksp(libs.androidx.room.compiler)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    implementation(libs.androidsvg.aar)
    implementation(libs.zxing.android.embedded)
    implementation(libs.play.services.code.scanner)
    implementation("androidx.credentials:credentials:1.7.0-alpha03")
    implementation("androidx.credentials:credentials-play-services-auth:1.7.0-alpha03");
}

// A release build must be signed: stop early with a clear message instead of
// quietly producing an "unsigned" APK that Android will refuse to install.
tasks.matching { it.name == "preReleaseBuild" }.configureEach {
    // Local copy, so doFirst does not capture the build script (configuration cache).
    val signingReady = releaseSigningConfigured
    doFirst {
        if (!signingReady) {
            throw GradleException(
                "Release signing is not set up. Copy keystore.properties.example to keystore.properties " +
                    "and fill it in (see README.txt, \"Making a signed release\")."
            )
        }
    }
}