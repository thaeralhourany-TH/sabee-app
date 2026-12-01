plugins {
    id("com.android.application")
}

android {
    namespace = "com.thaer.facialnerve"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.thaer.facialnerve"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("androidx.webkit:webkit:1.11.0")
implementation(platform("org.jetbrains.kotlin:kotlin-bom:1.8.22"))
}
