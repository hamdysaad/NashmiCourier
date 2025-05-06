plugins {
    id(Config.Plugins.androidLibrary)
    id(Config.Plugins.jetbrainskotlinAndroid)
    id(Config.Plugins.kotlinAndroid)
    id(Config.Plugins.kotlinKapt)
    alias(libs.plugins.hilt)
    alias(libs.plugins.ksp)
    id(Config.Plugins.kotlin_parcelize)

}

android {
    namespace = "com.shgardi.intro"
    compileSdk = Config.AppConfig.compileSdkVersion

    defaultConfig {
        minSdk = Config.AppConfig.minSdkVersion
        targetSdk = Config.AppConfig.compileSdkVersion
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = Config.sourceCompatibility
        targetCompatibility = Config.targetCompatibility
    }
    kotlinOptions {
        jvmTarget = Config.jvmTarget
    }



    buildFeatures {
        dataBinding = true
    }
}

dependencies {
    //===================== Base module=====================
    implementation(project("path" to Config.LocalModules.baseCore))
    implementation(project("path" to Config.LocalModules.baseNetwork))


    //=================hilt=================
    api(libs.hilt.android)
    ksp(libs.hilt.android.compiler)

    //=================Kotlin kts component=====================
    implementation(Libraries.fragment_ktx)
    implementation(Libraries.activity_ktx)

    //=================Dot Indicator=====================
    implementation(Libraries.dotsindicator)

    //=====================test=====================
    testImplementation(Libraries.junit)
    androidTestImplementation(Libraries.ext_junit)
    androidTestImplementation(Libraries.test_espresso)
}