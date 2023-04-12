import java.net.URI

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
        classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:1.7.20")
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
            credentials {
                username = "jp_g0om13tkheigjojbakuop6878r"
            }
        }

        // Configure the Maven repository address for the HMS Core SDK.
        maven(url = Config.Dependencies.huwawiPackUrl)



    }
}

tasks.register("clean", Delete::class) {
    delete(rootProject.buildDir)
}
