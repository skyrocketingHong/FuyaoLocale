import java.util.Properties
import com.android.build.api.variant.BuildConfigField

plugins {
    alias(libs.plugins.agp.application)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.hilt)
    alias(libs.plugins.ksp)
    id("ing.fuyaoskyrocket.ui.apk") version "27.0.0"
}

val appVersion = "27.3.0"
val appMarketingVersion = appVersion.removeSuffix(".0")
val appBuildTrain = "1D"
// The last committed release closed at cumulative build 137 (27.2 / 1C101).
// Keep the lifetime counter intact; 1D counts every later build reservation.
val appBuildSequenceOffset = 137
val androidVersionBase = appMarketingVersion.replace(".", "").toInt()

fuyaoApk {
    marketingVersion.set(appMarketingVersion)
    train.set(appBuildTrain)
    codeBase.set(androidVersionBase)
    sequenceOffset.set(appBuildSequenceOffset)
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
        // Static IDE defaults; actual artifacts use the shared build-number task.
        versionCode = "$androidVersionBase${"%03d".format(1)}".toInt()
        versionName = "${appBuildTrain}1"
        buildConfigField("String", "MARKETING_VERSION", "\"$appMarketingVersion\"")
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
        getByName("debug") {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
            signingConfig = signingConfigs.getByName("debug")
            manifestPlaceholders["appLabel"] = "Fuyao Locale Debug"
            if (providers.gradleProperty("fuyaoOptimizedPreview").orNull == "true") {
                isDebuggable = false
                isMinifyEnabled = true
                isShrinkResources = true
                proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            }
        }

        getByName("release") {
            // Preserve the publication id and name.
            signingConfig = releaseSigningConfig
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }

        create("debugUnsigned") {
            isDebuggable = true
            signingConfig = null
            applicationIdSuffix = ".debug.unsigned"
            versionNameSuffix = "-debug-unsigned"
            manifestPlaceholders["appLabel"] = "Fuyao Locale Debug Unsigned"
            // :hidden_api only publishes the built-in build types.
            matchingFallbacks += listOf("debug")
        }

        create("releaseUnsigned") {
            initWith(getByName("release"))
            signingConfig = null
            applicationIdSuffix = ".unsigned"
            versionNameSuffix = "-unsigned"
            manifestPlaceholders["appLabel"] = "Fuyao Locale Release Unsigned"
            matchingFallbacks += listOf("release")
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

androidComponents.onVariants { variant ->
    val build = variant.outputs.first().versionName.map { it.substringBefore('-') }
    checkNotNull(variant.buildConfigFields).put("BUILD_NUMBER", build.map {
        BuildConfigField("String", "\"$it\"", "Build train and invocation sequence")
    })
}

dependencies {
    debugImplementation("ing.fuyaoskyrocket.ui:diagnostics:27.0.0")
    add("debugUnsignedImplementation", "ing.fuyaoskyrocket.ui:diagnostics:27.0.0")
    implementation("ing.fuyaoskyrocket.ui:liquidglass:27.0.0")
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.json)

    debugImplementation(libs.ui.tooling)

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
