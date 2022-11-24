import java.net.URI
import com.android.build.gradle.internal.cxx.configure.gradleLocalProperties

buildscript {

    repositories {
        google()
        mavenCentral()
        maven(url = Config.Dependencies.huwawiPackUrl)
        maven(url = Config.Dependencies.jitPackURL)

    }
    dependencies {
        classpath(Config.Dependencies.gradleVersion)
        classpath(Config.Dependencies.kotlin)
        classpath(Config.Dependencies.appGalleryConnect)
        classpath(Config.Dependencies.google_services)
        classpath(Config.Dependencies.crashlytics)
        classpath(Config.Dependencies.hilt)
        classpath(Config.Dependencies.navigationSafeArgs)
        classpath(Config.Dependencies.google_secrets)

    }
}


allprojects {
    repositories {
        google()
        mavenCentral()

        flatDir {
            dirs("libs")
        }
        maven(url = Config.Dependencies.jitPackURL)

        maven {
            url = URI.create(Config.Dependencies.jitPackURL)
            credentials { username = gradleLocalProperties(rootDir).getProperty("auth_token") }
        }

        // Configure the Maven repository address for the HMS Core SDK.
        maven(url = Config.Dependencies.huwawiPackUrl)
    }
}

tasks.register("clean", Delete::class) {
    delete(rootProject.buildDir)
}
