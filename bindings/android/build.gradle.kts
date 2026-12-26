plugins {
    id("com.android.library")
    id("com.vanniktech.maven.publish")
}

// Copies every available language, libs/android-<arch>/<lang>/libtinykw.so, to build/jniLibs/<abi>/libtinykw_<lang>.so
val copyTinykwLibs = tasks.register<Sync>("copyTinykwLibs") {
    for ((abi, platform) in mapOf("arm64-v8a" to "android-arm64", "x86_64" to "android-x86_64")) {
        from("../../libs/$platform") {
            include("*/libtinykw.so")
            eachFile { path = "$abi/libtinykw_${path.substringBefore('/')}.so" }
        }
    }
    includeEmptyDirs = false
    into("build/jniLibs")
}
tasks.named("preBuild") { dependsOn(copyTinykwLibs) }

android {
    namespace = "com.tinykw"
    compileSdk = 37
    ndkVersion = "30.0.16248370"

    defaultConfig {
        minSdk = 24
        ndk { abiFilters += listOf("arm64-v8a", "x86_64") }
    }

    externalNativeBuild {
        cmake { path = file("src/main/cpp/CMakeLists.txt") }
    }

    sourceSets["main"].jniLibs.srcDir("build/jniLibs")
}

// Publishing to Maven Central: ./gradlew publishToMavenCentral
mavenPublishing {
    publishToMavenCentral()
    signAllPublications()
    coordinates("com.tinykw", "tinykw", "1.1.12")
    pom {
        name = "TinyKW"
        description = "Lightweight wake word detection and keyword spotting for Android"
        url = "https://tinykw.com"
        licenses {
            license {
                name = "Apache-2.0"
                url = "https://www.apache.org/licenses/LICENSE-2.0"
            }
        }
        developers {
            developer {
                id = "alexpg05"
                name = "alexpg05"
                url = "https://github.com/alexpg05"
            }
        }
        scm {
            url = "https://github.com/alexpg05/tinykw"
        }
    }
}
