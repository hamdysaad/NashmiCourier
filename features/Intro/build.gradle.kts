import org.jetbrains.kotlin.kapt3.base.Kapt.kapt

plugins {
    id(Config.Plugins.androidLibrary)
    id(Config.Plugins.jetbrainskotlinAndroid)
    id(Config.Plugins.kotlinAndroid)
    id(Config.Plugins.kotlinKapt)
    id(Config.Plugins.kotlin_parcelize)
    id(Config.Plugins.hilt)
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
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    kotlinOptions {
        jvmTarget = "1.8"
    }


    buildFeatures {
        dataBinding = true
    }
}

dependencies {
    //===================== Base module=====================
    implementation( project("path" to Config.LocalModules.baseCore) )
    implementation( project("path" to Config.LocalModules.baseNetwork))


    //=================hilt=================
    implementation(Libraries.hilt_android)
    kapt(Libraries.hilt_compiler)

    //=================Kotlin kts component=====================
    implementation(Libraries.fragment_ktx)
    implementation(Libraries.activity_ktx)

    //=================Dot Indicator=====================
    implementation(Libraries.dotsindicator)
    implementation(Libraries.custom_dot_indicator)

    //=====================test=====================
    testImplementation(Libraries.junit)
    androidTestImplementation(Libraries.ext_junit)
    androidTestImplementation(Libraries.test_espresso)



}