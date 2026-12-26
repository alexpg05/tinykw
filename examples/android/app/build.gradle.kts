plugins {
    id("com.android.application")
}

android {
    namespace = "com.tinykw.demo"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.tinykw.demo"
        minSdk = 24
        targetSdk = 37
    }
}

dependencies {
    implementation("com.tinykw:tinykw:1.1.11")
}
