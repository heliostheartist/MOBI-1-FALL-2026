import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
}

// Địa chỉ server lấy từ gradle.properties (có thể ghi đè bằng ~/.gradle/gradle.properties)
fun apiUrl(name: String, fallback: String): String =
    providers.gradleProperty(name).getOrElse(fallback)

android {
    namespace = "com.example.blow_nexus"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.blow_nexus"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        buildConfigField("String", "API_BASE_URL", "\"${providers.gradleProperty("API_BASE_URL").orElse("http://10.0.2.2:3000/api/v1").get()}\"")
        buildConfigField("long", "ATTENDANCE_EVENT_ID", providers.gradleProperty("ATTENDANCE_EVENT_ID").orElse("10").get() + "L")
    }
    buildFeatures { buildConfig = true }

    buildFeatures {
        viewBinding = true
        buildConfig = true
    }

    // Ký bản release: tạo keystore.properties (không commit) gồm storeFile, storePassword, keyAlias, keyPassword.
    val keystoreProps = Properties().apply {
        val f = rootProject.file("keystore.properties")
        if (f.exists()) f.inputStream().use { load(it) }
    }
    signingConfigs {
        if (keystoreProps.containsKey("storeFile")) {
            create("release") {
                storeFile = rootProject.file(keystoreProps.getProperty("storeFile"))
                storePassword = keystoreProps.getProperty("storePassword")
                keyAlias = keystoreProps.getProperty("keyAlias")
                keyPassword = keystoreProps.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        debug {
            buildConfigField("String", "API_BASE_URL", "\"${apiUrl("API_BASE_URL_DEBUG", "http://10.0.2.2:3000/api/v1/")}\"")
            manifestPlaceholders["usesCleartextTraffic"] = "true"   // chỉ bản debug được dùng HTTP
        }
        release {
            buildConfigField("String", "API_BASE_URL", "\"${apiUrl("API_BASE_URL_RELEASE", "https://example.com/api/v1/")}\"")
            manifestPlaceholders["usesCleartextTraffic"] = "false"
            signingConfigs.findByName("release")?.let { signingConfig = it }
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
}

dependencies {
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)
    implementation(libs.androidx.fragment.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.navigation.fragment.ktx)
    implementation(libs.androidx.navigation.ui.ktx)
    implementation(libs.androidx.recyclerview)
    implementation(libs.androidx.swiperefreshlayout)
    implementation(libs.androidx.security.crypto)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging)
    implementation(libs.gson)
    implementation(libs.coil)
    implementation(libs.androidx.camera.core)
    implementation(libs.androidx.camera.camera2)
    implementation(libs.androidx.camera.lifecycle)
    implementation(libs.androidx.camera.view)
    implementation(libs.mlkit.barcode)
    implementation(libs.zxing.core)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
}
