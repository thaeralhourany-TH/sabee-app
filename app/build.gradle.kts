plugins {
    id("com.android.application")
}

// Upload key for Google Play comes from GitHub secrets (never stored in the repo)
val ksPath: String? = System.getenv("KEYSTORE_PATH")

android {
    namespace = "com.thaer.facialnerve"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.thaeralhourany.facialnerve"
        minSdk = 26
        targetSdk = 36
        versionCode = (System.getenv("VERSION_CODE") ?: "1").toInt()
        versionName = "1.0"
    }

    signingConfigs {
        if (ksPath != null) {
            create("release") {
                storeFile = file(ksPath)
                storePassword = System.getenv("KEYSTORE_PASSWORD")
                keyAlias = System.getenv("KEY_ALIAS")
                keyPassword = System.getenv("KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            if (ksPath != null) signingConfig = signingConfigs.getByName("release")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation("androidx.appcompat:appcompat:1.7.1")
    implementation("androidx.webkit:webkit:1.14.0")
    implementation(platform("org.jetbrains.kotlin:kotlin-bom:1.8.22"))
}
