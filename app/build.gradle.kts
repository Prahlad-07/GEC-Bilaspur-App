/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2024-12-03
 */
import java.util.Properties
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
    alias(libs.plugins.google.services)
}

val secrets = Properties().apply {
    val secretsFile = rootProject.file("secrets.properties")
    if (secretsFile.exists()) {
        secretsFile.inputStream().use { load(it) }
    }
}

val secretPlaceholders = setOf("your_cloud_name", "your_api_key", "your_api_secret")

fun secret(key: String, fallback: String = ""): String =
    secrets.getProperty(key)?.trim()?.takeIf { it.isNotEmpty() && it !in secretPlaceholders } ?: fallback

val missingCloudinarySecrets = listOf("CLOUDINARY_API_KEY", "CLOUDINARY_API_SECRET").filter { secret(it).isEmpty() }

if (missingCloudinarySecrets.isNotEmpty()) {
    logger.warn(
        "secrets.properties has no ${missingCloudinarySecrets.joinToString()}: deleting banners and " +
            "managing faculty images or notice PDFs will fail in this build."
    )
}

tasks.matching { it.name == "preReleaseBuild" }.configureEach {
    val missingSecrets = missingCloudinarySecrets
    doFirst {
        if (missingSecrets.isNotEmpty()) {
            throw GradleException(
                "Release builds need ${missingSecrets.joinToString()} in secrets.properties " +
                    "(see secrets.properties.example)."
            )
        }
    }
}

android {
    namespace = "com.example.gecbadminapp"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.gecbadminapp"
        minSdk = 31
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        buildConfigField("String", "CLOUDINARY_CLOUD_NAME", "\"${secret("CLOUDINARY_CLOUD_NAME", "dmjori0fh")}\"")
        buildConfigField("String", "CLOUDINARY_API_KEY", "\"${secret("CLOUDINARY_API_KEY")}\"")
        buildConfigField("String", "CLOUDINARY_API_SECRET", "\"${secret("CLOUDINARY_API_SECRET")}\"")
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

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_11)
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)

    implementation(libs.androidx.navigation.compose)

    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.auth)
    implementation(libs.firebase.firestore)
    implementation(libs.firebase.appcheck.playintegrity)

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.androidx.hilt.navigation.compose)

    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.coroutines.play.services)

    implementation(libs.coil.compose)
    implementation(libs.okhttp)
    implementation(libs.cloudinary.android)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)

    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)

    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
