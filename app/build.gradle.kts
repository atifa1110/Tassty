import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    id("kotlin-parcelize")
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
    alias(libs.plugins.google)
    alias(libs.plugins.kover)
}

val localProps = Properties()
val localFile = rootProject.file("local.properties")
if (localFile.exists()) {
    localFile.inputStream().use { localProps.load(it) }
}

val mapsApiKey: String = localProps.getProperty("MAPS_API_KEY") ?: ""
val publishApiKey: String = localProps.getProperty("STRIPE_PUBLISH_KEY") ?: ""
val streamKey: String = localProps.getProperty("STREAM_API_KEY") ?: ""

android {
    namespace = "com.example.tassty"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.tassty"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        manifestPlaceholders["MAPS_API_KEY"] = mapsApiKey

        buildConfigField("String", "MAPS_API_KEY", "\"$mapsApiKey\"")
        buildConfigField("String", "STRIPE_PUBLISH_KEY", "\"$publishApiKey\"")
        buildConfigField("String", "STREAM_API_KEY", "\"$streamKey\"")
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
            isMinifyEnabled = false
            isShrinkResources = false
            isDebuggable = true
            //applicationIdSuffix = ".debug"
        }
    }
    compileOptions {
        isCoreLibraryDesugaringEnabled = true
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
        buildConfig = true
        viewBinding = true
    }
    testOptions{
        unitTests{
            isIncludeAndroidResources = true
        }
    }
}

dependencies {
    coreLibraryDesugaring(libs.desugar.jdk.libs)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.lifecycle.process)
    implementation(libs.androidx.compose.foundation)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)

    implementation(libs.material.icons.core)
    implementation(libs.material.icons.extended)
    implementation(libs.coil.compose)

    implementation(libs.maps.compose)
    implementation(libs.google.play.services.maps)
    implementation(libs.google.play.services.location)

    implementation(libs.androidx.foundation)
    implementation(libs.compose.material)

    implementation(libs.accompanist.navigation.material)
    implementation(libs.accompanist.navigation.animation)

    implementation(libs.androidx.lifecycle.viewmodel.compose)

    implementation(libs.threeten.abp)

    implementation(libs.retrofit)
    implementation(libs.retrofitGson)
    implementation(libs.okhttp)
    implementation(libs.okhttpLogging)
    implementation(libs.gson)

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.hilt.navigation.compose)

    // CameraX
    implementation(libs.androidx.camera.camera2)
    implementation(libs.androidx.camera.lifecycle)
    implementation(libs.androidx.camera.view)

    // ML Kit OCR
    implementation(libs.mlkit.text.recognition)

    // WorkManager
    implementation(libs.androidx.work.runtime.ktx)
    implementation(libs.androidx.hilt.work)
    ksp(libs.androidx.hilt.compiler)

    implementation(libs.navigation.compose)

    implementation(libs.core.splashscreen)
    implementation(libs.core.ktx)

    implementation(libs.accompanist.systemuicontroller)
    implementation(libs.compose.runtime.livedata)
    implementation(libs.stripe.android)

    implementation(libs.lottie.compose)
    implementation(libs.stream.chat.client)
    implementation(libs.stream.chat.compose)
    implementation(libs.stream.chat.offline)

    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.messaging)
    implementation(libs.firebase.analytics)
    implementation(libs.stream.chat.push.firebase)
    implementation(libs.stream.push.delegate)

    implementation(libs.androidx.paging.runtime)
    implementation(libs.androidx.paging.compose)
    implementation(libs.androidx.paging.common)
    testImplementation(libs.androidx.paging.testing)

    implementation(libs.canhub.cropper)
    implementation(libs.kotlinx.collections.immutable)

    implementation(libs.maps.utils)

    testImplementation(libs.junit)
    testImplementation(libs.androidx.ui.test.manifest)
    testImplementation(libs.androidx.ui.test.junit4)
    testImplementation(libs.robolectric)
    testImplementation(libs.mockk.agent)
    testImplementation(libs.turbine)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.threeten.bp) {
        exclude(group = "com.jakewharton.threetenabp", module = "threetenabp")
    }

    androidTestImplementation(libs.mockk.android)

    implementation(project(":core"))

}

koverReport {
    defaults {
        xml { onCheck = true }
        html { onCheck = true }
        filters {
            includes {
                packages("com.example.tassty")
            }
        }
    }
}