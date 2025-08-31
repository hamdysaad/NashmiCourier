buildscript {
    repositories {
        google()
        mavenCentral()
        maven(url = Config.Dependencies.huwawiPackUrl)
        maven(url = Config.Dependencies.jitPackURL)
        maven {
            url = uri(Config.Dependencies.jitPackURL)
            credentials {
                username = "jp_g0om13tkheigjojbakuop6878r"
            }
        }

    }
    dependencies {
        classpath(Config.Dependencies.appGalleryConnect)
        classpath(Config.Dependencies.google_secrets)
    }
}

tasks.register("clean", Delete::class) {
    delete(rootProject.buildDir)
}

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.hilt) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.compose.compiler) apply false
    id ("com.google.firebase.crashlytics") version "3.0.3" apply false
    id ("com.google.gms.google-services") version "4.4.2" apply false
    id ("com.google.firebase.appdistribution") version "5.1.1" apply false
    id ("androidx.navigation.safeargs") version "2.8.6" apply false
    alias(libs.plugins.android.library) apply false
    id("com.google.android.libraries.mapsplatform.secrets-gradle-plugin") version "2.0.1"

}


