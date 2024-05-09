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

tasks.register("clean", Delete::class) {
    delete(rootProject.buildDir)
}
