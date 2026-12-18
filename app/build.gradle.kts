import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
}

val localProps = mutableMapOf<String, String>()
val localFile = rootProject.file("local.properties")
if (localFile.exists()) {
    localFile.readLines().forEach { line ->
        val trimmed = line.trim()
        if (trimmed.isEmpty() || trimmed.startsWith("#") || !trimmed.contains("=")) return@forEach
        val key = trimmed.substringBefore("=").trim()
        val value = trimmed.substringAfter("=").trim()
        localProps[key] = value
    }
}

fun prop(name: String, fallback: String = ""): String =
    (project.findProperty(name) as String?)
        ?: localProps[name]
        ?: System.getenv(name)
        ?: fallback

val keystoreProperties = Properties()
val keystorePropertiesFile = rootProject.file("keystore.properties")
if (keystorePropertiesFile.exists()) {
    keystorePropertiesFile.inputStream().use { keystoreProperties.load(it) }
}

fun signingValue(propertyKey: String, envKey: String): String? =
    keystoreProperties.getProperty(propertyKey)?.takeIf { it.isNotBlank() }
        ?: System.getenv(envKey)?.takeIf { it.isNotBlank() }

android {
    namespace = "uk.co.baycab.driver"
    compileSdk = 36

    defaultConfig {
        applicationId = "uk.co.baycab.driver"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        buildConfigField("String", "DEVICE_NAME", "\"baycab-driver-android\"")
    }

    flavorDimensions += "env"
    productFlavors {
        create("local") {
            dimension = "env"
            applicationIdSuffix = ".local"
            val apiBase = prop("API_BASE_URL_LOCAL", "http://10.0.2.2:8000/")
            buildConfigField("String", "API_BASE_URL", "\"$apiBase\"")
            buildConfigField("String", "APP_ENV", "\"local\"")
            resValue("string", "app_name", "BayCab Driver (Local)")
        }
        create("staging") {
            dimension = "env"
            applicationIdSuffix = ".testing"
            val apiBase = prop("API_BASE_URL_TESTING", "https://api-testing.example.invalid/")
            buildConfigField("String", "API_BASE_URL", "\"$apiBase\"")
            buildConfigField("String", "APP_ENV", "\"testing\"")
            resValue("string", "app_name", "BayCab Driver (Testing)")
        }
        create("prod") {
            dimension = "env"
            val apiBase = prop("API_BASE_URL_PROD", "https://baycab.uk/")
            buildConfigField("String", "API_BASE_URL", "\"$apiBase\"")
            buildConfigField("String", "APP_ENV", "\"prod\"")
            resValue("string", "app_name", "BayCab Driver")
        }
    }

    signingConfigs {
        create("release") {
            val storeFilePath = signingValue("storeFile", "BAYCAB_DRIVER_UPLOAD_STORE_FILE")
            val storePass = signingValue("storePassword", "BAYCAB_DRIVER_UPLOAD_STORE_PASSWORD")
            val alias = signingValue("keyAlias", "BAYCAB_DRIVER_UPLOAD_KEY_ALIAS")
            val keyPass = signingValue("keyPassword", "BAYCAB_DRIVER_UPLOAD_KEY_PASSWORD")
            if (!storeFilePath.isNullOrBlank() && !storePass.isNullOrBlank() &&
                !alias.isNullOrBlank() && !keyPass.isNullOrBlank()
            ) {
                storeFile = file(storeFilePath)
                storePassword = storePass
                keyAlias = alias
                keyPassword = keyPass
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            val releaseSigning = signingConfigs.getByName("release")
            if (releaseSigning.storeFile?.exists() == true) {
                signingConfig = releaseSigning
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    testOptions {
        unitTests.isReturnDefaultValues = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.10.01")
    implementation(composeBom)
    androidTestImplementation(composeBom)

    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.core:core-splashscreen:1.0.1")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.navigation:navigation-compose:2.8.4")
    implementation("androidx.datastore:datastore-preferences:1.1.1")

    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")

    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")
    implementation("com.jakewharton.retrofit:retrofit2-kotlinx-serialization-converter:1.0.0")

    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.9.0")
    testImplementation("com.squareup.okhttp3:mockwebserver:4.12.0")
    testImplementation("com.squareup.okhttp3:okhttp:4.12.0")

    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.6.1")
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
}