plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "ng.wimika.samplebankapp"
    compileSdk = 35

    defaultConfig {
        applicationId = "ng.wimika.samplebankapp"
        minSdk = 26
        targetSdk = 35
        versionCode = 7
        versionName = "1.0.6"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        val sabiBankBaseUrl = providers.environmentVariable("SABI_BANK_BASE_URL")
            .orElse(providers.gradleProperty("SABI_BANK_BASE_URL"))
            .orElse("https://moneyguard-sabi-ivcws2bpua-ue.a.run.app/")
            .get()
        buildConfigField("String", "SABI_BANK_BASE_URL", "\"$sabiBankBaseUrl\"")
        val moneyGuardApiBaseUrl = providers.environmentVariable("MONEYGUARD_API_BASE_URL")
            .orElse(providers.gradleProperty("MONEYGUARD_API_BASE_URL"))
            .orElse("https://moneyguard-api-ivcws2bpua-ue.a.run.app/")
            .get()
        buildConfigField("String", "MONEYGUARD_API_BASE_URL", "\"$moneyGuardApiBaseUrl\"")
        manifestPlaceholders["usesCleartextTraffic"] = "false"
    }

    // Dedicated sample-bank signing key (user ruling 2026-12-06). The keystore and its password
    // live only in the estate's Secret Manager; the build reads them from the environment:
    // SAMPLEBANK_KEYSTORE_FILE (PKCS12 path), SAMPLEBANK_KEYSTORE_PASSWORD, SAMPLEBANK_KEY_ALIAS.
    // Its SHA-256 digest must be registered for partner 101 / this package on the target estate
    // (PartnerAndroidClients and bank-directory row), or HostAssisted returns caller_not_authorised.
    // When unset, builds fall back to the machine's debug key (PartnerOnly only).
    val sampleBankKeystore = providers.environmentVariable("SAMPLEBANK_KEYSTORE_FILE").orNull
    val sampleBankSigning = sampleBankKeystore?.let { path ->
        signingConfigs.create("sampleBank") {
            storeFile = file(path)
            storeType = "pkcs12"
            storePassword = providers.environmentVariable("SAMPLEBANK_KEYSTORE_PASSWORD").get()
            keyAlias = providers.environmentVariable("SAMPLEBANK_KEY_ALIAS").orElse("samplebank").get()
            keyPassword = storePassword
        }
    }
    if (sampleBankSigning == null) {
        logger.warn("Sample bank: SAMPLEBANK_KEYSTORE_FILE not set; signing with the debug key")
    }

    buildTypes {
        debug {
            manifestPlaceholders["usesCleartextTraffic"] = "true"
            sampleBankSigning?.let { signingConfig = it }
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            // No keystore is committed; see the sampleBank signing config above.
            signingConfig = sampleBankSigning ?: signingConfigs.getByName("debug")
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
        buildConfig = true
        compose = true
    }
}

dependencies {
    implementation(files("libs/moneyguard-sdk-release.aar"))
    implementation(files("libs/moneyguard-sdk-commons-release.aar"))
    implementation(files("libs/moneyguard-sdk-auth-release.aar"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation("androidx.lifecycle:lifecycle-process:2.7.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.7.0")
    implementation("androidx.security:security-crypto:1.0.0")
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
    implementation("androidx.compose.material:material-icons-extended-android:1.6.7")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.7.3")

    implementation(libs.okhttp3)
    implementation(libs.retrofit)
    implementation(libs.gson)
    implementation(libs.okhttp3.logging)
    implementation(libs.gson.converter)


    implementation("joda-time:joda-time:2.12.5")
    implementation("com.google.android.gms:play-services-location:21.2.0")
    implementation(libs.coil.compose)
}
