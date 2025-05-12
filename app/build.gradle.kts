val roomVersion = "2.7.1"

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    id("kotlin-kapt") // ✅ Add kapt here
    kotlin("plugin.serialization") version "1.9.0"
}



android {
    namespace = "no.uio.ifi.in2000.team5"
    compileSdk = 35

    defaultConfig {
        applicationId = "no.uio.ifi.in2000.team5"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    testOptions {
        unitTests.isReturnDefaultValues = true
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    // Replace deprecated 'packagingOptions' with 'packaging'
    packaging {
        resources {
            excludes += "META-INF/LICENSE.md"
            excludes += "META-INF/LICENSE-notice.md"
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.play.services.auth)
    implementation(libs.firebase.crashlytics.buildtools)
    implementation(libs.protolite.well.known.types)
    implementation(libs.androidx.navigation.runtime.android)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.runtime)

    implementation(libs.androidx.tv.material)

    implementation(libs.androidx.room.common.jvm)
    implementation(libs.androidx.room.runtime.android)
    implementation(libs.core.ktx)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
    implementation("io.ktor:ktor-client-core:2.3.4")
    implementation("io.ktor:ktor-client-android:2.3.4")
    implementation("io.ktor:ktor-client-content-negotiation:2.3.4")
    implementation("io.ktor:ktor-serialization-kotlinx-json:2.3.4")
    implementation("io.ktor:ktor-client-auth:2.3.4")
    testImplementation ("io.ktor:ktor-client-mock:2.3.4")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.6.1")
    implementation("com.squareup.okhttp3:okhttp:4.9.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.6.0")
    implementation ("androidx.compose.ui:ui:1.4.3")
    implementation ("androidx.compose.foundation:foundation:1.4.3")

    // mapbox
    implementation("com.mapbox.maps:android:11.10.3")
    // updated version for mapbox compose:
    // when making custom mapboxMap style, make sure its on the same version
    implementation("com.mapbox.extension:maps-compose:11.11.0")


    // Search SDK autofill dependencies
    implementation("com.mapbox.search:autofill:2.8.0-rc.1")
    implementation("com.mapbox.search:discover:2.8.0-rc.1")
    implementation("com.mapbox.search:place-autocomplete:2.8.0-rc.1")
    implementation("com.mapbox.search:offline:2.8.0-rc.1")
    implementation("com.mapbox.search:mapbox-search-android:2.8.0-rc.1")
    implementation("com.mapbox.search:mapbox-search-android-ui:2.8.0-rc.1")



    // this is for testing purposes:
    testImplementation("com.squareup.okhttp3:mockwebserver:4.12.0")


    // Compose dependencies, potentially for the autofill UI, dont know really
    implementation("androidx.compose.ui:ui-tooling-preview:1.4.0")
    implementation("androidx.activity:activity-compose:1.7.0")

    //TDD
    // ... other dependencies
    implementation ("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.7.3") // Or latest
    implementation ("io.mockk:mockk:1.13.5") // Or latest
    implementation ("androidx.arch.core:core-testing")
    implementation ("androidx.arch.core:core-testing:2.2.0")
    // ...

    // Mathias la til
    implementation("io.ktor:ktor-client-core:2.3.4")
    implementation("io.ktor:ktor-client-android:2.3.4")
    implementation("io.ktor:ktor-client-content-negotiation:2.3.4")
    implementation("io.ktor:ktor-serialization-kotlinx-json:2.3.4")
    implementation("io.ktor:ktor-client-auth:2.3.4")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.6.1")
    implementation("com.squareup.okhttp3:okhttp:4.9.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.6.0")
    implementation ("androidx.compose.ui:ui:1.4.3")
    implementation ("androidx.compose.foundation:foundation:1.4.3")

    implementation (libs.androidx.material.icons.extended)

    //YCharts
    implementation("androidx.core:core-ktx:1.16.0")
    implementation ("co.yml:ycharts:2.1.0")
    implementation("org.locationtech.jts:jts-core:1.19.0")
    implementation ("androidx.constraintlayout:constraintlayout-compose:1.0.1")
//Room database

    implementation("androidx.room:room-runtime:$roomVersion")
    kapt("androidx.room:room-compiler:$roomVersion")

    testImplementation(kotlin("test"))






    // Haze for backdrop-blur
    implementation("dev.chrisbanes.haze:haze-android:0.7.0")
    implementation("dev.chrisbanes.haze:haze-jetpack-compose:0.7.0")
    implementation("dev.chrisbanes.haze:haze-materials:0.7.0")

    // Ktor, not sure if nessecary.
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.5.1")


    // Used to find solar azimuth
    implementation(libs.solarpositioning)




}

