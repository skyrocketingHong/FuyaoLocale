import java.util.Properties

plugins {
    alias(libs.plugins.agp.application)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.hilt)
    alias(libs.plugins.ksp)
    id("ing.fuyaoskyrocket.ui.apk") version "27.0.0"
}

val appVersion = "27.3.0"
fuyaoApk {
    productVersion.set(appVersion)
}

private val signingProperties = Properties()
private val signingPropertiesFile = rootProject.file("signing.properties")
private val hasPrivateSigningProperties = signingPropertiesFile.isFile && runCatching {
    signingPropertiesFile.inputStream().use(signingProperties::load)
    listOf("storeFile", "storePassword", "keyAlias", "keyPassword")
        .all { signingProperties.getProperty(it)?.isNotBlank() == true }
}.getOrDefault(false)

android {
    namespace = "ing.fuyaoskyrocket.applocale"
    compileSdk = 37
    compileSdkMinor = 2

    defaultConfig {
        applicationId = "ing.fuyaoskyrocket.applocale"
        minSdk = 33
        targetSdk = 37
        manifestPlaceholders["appLabel"] = "Fuyao Locale"
    }

    val releaseSigningConfig = if (hasPrivateSigningProperties) {
        signingConfigs.create("privateRelease") {
            storeFile = rootProject.file(signingProperties.getProperty("storeFile"))
            storePassword = signingProperties.getProperty("storePassword")
            keyAlias = signingProperties.getProperty("keyAlias")
            keyPassword = signingProperties.getProperty("keyPassword")
        }
    } else {
        // Match Fuyao Color: keep Release locally installable until the private
        // signing properties are present, then prefer the private key automatically.
        signingConfigs.getByName("debug")
    }

    buildTypes {
        release {
            // Preserve the publication id and name.
            signingConfig = releaseSigningConfig
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
            isDebuggable = true
            signingConfig = signingConfigs.getByName("debug")
            applicationIdSuffix = ".beta"
            manifestPlaceholders["appLabel"] = "Fuyao Locale Beta"
        }
        create("debugUnsigned") {
            initWith(getByName("debug"))
            signingConfig = null
            applicationIdSuffix = ".beta.unsigned"
            manifestPlaceholders["appLabel"] = "Fuyao Locale Beta Unsigned"
            matchingFallbacks += "debug"
        }
        create("releaseUnsigned") {
            initWith(getByName("release"))
            signingConfig = null
            applicationIdSuffix = ".unsigned"
            manifestPlaceholders["appLabel"] = "Fuyao Locale Release Unsigned"
            matchingFallbacks += "release"
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
    buildFeatures {
        buildConfig = true
        compose = true
        aidl = true
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    debugImplementation("ing.fuyaoskyrocket.ui:diagnostics:27.0.0")
    add("debugUnsignedImplementation", "ing.fuyaoskyrocket.ui:diagnostics:27.0.0")
    debugImplementation(libs.ui.tooling)
    implementation("ing.fuyaoskyrocket.ui:liquidglass:27.0.0")
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.json)


    implementation(libs.libsu.core)
    implementation(libs.libsu.service)

    implementation(libs.core.ktx)
    implementation(libs.lifecycle.runtime.ktx)
    implementation(libs.lifecycle.runtime.compose)
    implementation(libs.activity.compose)
    implementation(platform(libs.compose.bom))
    implementation(libs.ui)
    implementation(libs.ui.graphics)
    implementation(libs.ui.tooling.preview)
    implementation(libs.material3)
    implementation(libs.material2)
    implementation(libs.material.icons.extended)

    // Material 3 Adaptive window information
    implementation(libs.adaptive)

    // Material Components (XML theme parent)
    implementation(libs.material)

    implementation(libs.navigation.compose)
    implementation(libs.hilt.navigation.compose)

    implementation(libs.hilt.android)
    ksp(libs.hilt.android.compiler)
    // Hilt 2.60.1 bundles a 2.3 reader, but newer Compose artifacts carry Kotlin 2.5 metadata.
    ksp("org.jetbrains.kotlin:kotlin-metadata-jvm:${libs.versions.kotlin.get()}")

    implementation(libs.shizuku.api)
    implementation(libs.shizuku.provider)

    implementation(libs.hiddenapibypass)

    // Miuix colour system for the Miuix theme
    implementation(libs.miuix.ui)
    implementation(libs.miuix.icons)
    implementation(libs.miuix.blur)

    compileOnly(project(":hidden_api"))
}
