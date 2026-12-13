
plugins {
    alias(libs.plugins.android.application)
    id("com.google.devtools.ksp")
    id("com.jaredsburrows.license") version "0.9.91"
}

android {
    namespace = "com.glorboflorbo.focusfinder"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.glorboflorbo.focusfinder"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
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
    implementation(libs.play.services.location)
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