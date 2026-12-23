
plugins {
    id("com.android.application")
}

android {
    namespace = "dev.cathoderaytube.cryptobench"
    compileSdk = 36

    defaultConfig {
        applicationId = "dev.cathoderaytube.cryptobench"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

}

dependencies {
    implementation("dev.moq:moq:0.4.4")

    implementation("dev.moq:moq-ffi:0.4.4") {
        version {
            strictly("0.4.4")
        }
    }

    implementation("dev.moq:moq-ffi-android:0.4.4") {
        version {
            strictly("0.4.4")
        }
    }
}
