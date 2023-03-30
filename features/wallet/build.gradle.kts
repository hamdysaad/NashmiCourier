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
    namespace = "shgardi.finance.wallet"
    compileSdk = Config.AppConfig.compileSdkVersion

    defaultConfig {
        minSdk = Config.AppConfig.minSdkVersion
        targetSdk = Config.AppConfig.compileSdkVersion
        testInstrumentationRunner = Config.AppConfig.testRunner
    }

    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
            isShrinkResources = false
            proguardFiles(getDefaultProguardFile("proguard-android.txt"), "proguard-rules.pro")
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

    //===================== Base module=====================
    implementation(project("path" to Config.LocalModules.baseCore))
    implementation(project("path" to Config.LocalModules.baseNetwork))
    implementation(project("path" to Config.LocalModules.baseAuth))
    implementation(project("path" to Config.LocalModules.FinanceModule.walletLibrary))
    implementation(project("path" to Config.LocalModules.FinanceModule.wallet_transactions))
    implementation(project("path" to Config.LocalModules.FinanceModule.chargeWallet))
    implementation(project("path" to Config.LocalModules.FinanceModule.save_cards))

    implementation(Libraries.shimmer)

    //=================Android component=====================
    implementation(Libraries.appcompat)
    //implementation(Libraries.material)
    implementation("com.google.android.material:material:1.7.0")
    implementation(Libraries.constraintlayout)
    implementation(Libraries.android_core)

    //=================hilt=================
    implementation(Libraries.hilt_android)
    kapt(Libraries.hilt_compiler)
}