
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("kotlin-kapt")
    id("com.google.dagger.hilt.android")
    id("kotlinx-serialization")
}

val releaseApiBaseUrl = providers.gradleProperty("CAMPUSONE_API_BASE_URL")
    .orElse(providers.environmentVariable("CAMPUSONE_API_BASE_URL"))
    .orNull
val releaseStoreFile = providers.environmentVariable("CAMPUSONE_RELEASE_STORE_FILE").orNull
val releaseStorePassword = providers.environmentVariable("CAMPUSONE_RELEASE_STORE_PASSWORD").orNull
val releaseKeyAlias = providers.environmentVariable("CAMPUSONE_RELEASE_KEY_ALIAS").orNull
val releaseKeyPassword = providers.environmentVariable("CAMPUSONE_RELEASE_KEY_PASSWORD").orNull
val releaseSigningConfigured = listOf(
    releaseStoreFile,
    releaseStorePassword,
    releaseKeyAlias,
    releaseKeyPassword
).all { !it.isNullOrBlank() }

android {
    namespace = "com.campusone.app"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.campusone.app"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
        
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        
        vectorDrawables {
            useSupportLibrary = true
        }

        buildConfigField("String", "BASE_URL", "\"https://t2xm5bj3-8080.inc1.devtunnels.ms/\"")
    }

    signingConfigs {
        if (releaseSigningConfigured) {
            create("release") {
                storeFile = file(checkNotNull(releaseStoreFile))
                storePassword = releaseStorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            if (releaseSigningConfigured) {
                signingConfig = signingConfigs.getByName("release")
            }
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            buildConfigField(
                "String",
                "BASE_URL",
                "\"${releaseApiBaseUrl ?: "https://api.campusone.com/"}\""
            )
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
    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.3"
    }
}

val validateReleaseDistribution = tasks.register("validateReleaseDistribution") {
    doLast {
        val missingSigning = listOf(
            "CAMPUSONE_RELEASE_STORE_FILE",
            "CAMPUSONE_RELEASE_STORE_PASSWORD",
            "CAMPUSONE_RELEASE_KEY_ALIAS",
            "CAMPUSONE_RELEASE_KEY_PASSWORD"
        ).filter { name ->
            when (name) {
                "CAMPUSONE_RELEASE_STORE_FILE" -> releaseStoreFile.isNullOrBlank()
                "CAMPUSONE_RELEASE_STORE_PASSWORD" -> releaseStorePassword.isNullOrBlank()
                "CAMPUSONE_RELEASE_KEY_ALIAS" -> releaseKeyAlias.isNullOrBlank()
                else -> releaseKeyPassword.isNullOrBlank()
            }
        }
        if (missingSigning.isNotEmpty()) {
            throw GradleException("Release packaging requires signing configuration: ${missingSigning.joinToString()}")
        }
        if (releaseApiBaseUrl.isNullOrBlank()
            || !releaseApiBaseUrl.startsWith("https://")
            || !releaseApiBaseUrl.endsWith("/")
        ) {
            throw GradleException(
                "Release packaging requires CAMPUSONE_API_BASE_URL to be an HTTPS URL ending in '/'."
            )
        }
    }
}

tasks.configureEach {
    if (name == "preReleaseBuild" || name == "assemble" || name == "assembleRelease" || name == "bundleRelease") {
        dependsOn(validateReleaseDistribution)
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.7.0")
    
    // Compose
    implementation("androidx.activity:activity-compose:1.8.2")
    implementation(platform("androidx.compose:compose-bom:2024.02.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.7.0")
    implementation("androidx.navigation:navigation-compose:2.7.7")
    implementation("androidx.hilt:hilt-navigation-compose:1.2.0")

    // Hilt
    implementation("com.google.dagger:hilt-android:2.48")
    kapt("com.google.dagger:hilt-android-compiler:2.48")

    // Network
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.jakewharton.retrofit:retrofit2-kotlinx-serialization-converter:1.0.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")
    
    // Serialization
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.0")

    // DataStore (Secure Prefs later maybe, for now simple encrypted shared prefs via security-crypto or datastore)
    implementation("androidx.security:security-crypto:1.1.0-alpha06")

    // Tests
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.7.3")
    testImplementation("io.mockk:mockk:1.13.8")
}
