plugins {
    id(Config.Plugins.androidLibrary)
    id(Config.Plugins.jetbrainskotlinAndroid)
    id(Config.Plugins.kotlinAndroid)
    id(Config.Plugins.kotlinKapt)
    id(Config.Plugins.hilt)
    id(Config.Plugins.kotlin_parcelize)
    id(Config.Plugins.navigationSafeArgs)
}

android {
    namespace = "com.shgardi.courier.talqa"
    compileSdk = Config.AppConfig.compileSdkVersion

    defaultConfig {
        minSdk = Config.AppConfig.minSdkVersion
        targetSdk = Config.AppConfig.compileSdkVersion
        testInstrumentationRunner = Config.AppConfig.testRunner

        consumerProguardFiles("consumer-rules.pro")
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
        viewBinding = true
    }
}

dependencies {

    //=================core ktx=================
    implementation(Libraries.android_core)
    implementation(Libraries.appcompat)

    //=====================Google Material=====================
    implementation(Libraries.material)
    //=====================test=====================
    testImplementation(Libraries.junit)
    androidTestImplementation(Libraries.ext_junit)
    androidTestImplementation(Libraries.test_espresso)


    //=================hilt=================
    implementation(Libraries.hilt_android)
    kapt(Libraries.hilt_compiler)


    //=================Base module=================
    implementation(project("path" to Config.LocalModules.baseNetwork))
    implementation(project("path" to Config.LocalModules.baseCore))
    implementation(project("path" to Config.LocalModules.baseNavigation))
    implementation(project("path" to Config.LocalModules.basePolygons))
    implementation(project("path" to Config.LocalModules.baseAuth))
    implementation(project("path" to Config.LocalModules.utils_lib))

    //==================progressBar==============
    implementation (Libraries.SeekArc)
    implementation (Libraries.RoundedProgressBar)

    implementation(Libraries.shimmer)
}