import com.android.build.gradle.internal.api.BaseVariantOutputImpl

plugins {
    id(Config.Plugins.androidApplication)
    id(Config.Plugins.kotlinAndroid)
    id(Config.Plugins.kotlinKapt)
    id(Config.Plugins.crashlytics)
    id(Config.Plugins.google_services)
    id(Config.Plugins.agconnect)
    id(Config.Plugins.navigationSafeArgs)
    id(Config.Plugins.hilt)
    id(Config.Plugins.google_secrets)
    id(Config.Plugins.kotlin_parcelize)
//    id("org.gradle.kotlin.kotlin-dsl") version "4.0.0-alpha02"
//    id(Config.Plugins.checkDependencyUpdates) version "1.5.0"

}

android {
//    compileSdkVersion 33
//    defaultConfig {
//        applicationId "com.mnasat.nashmi.courier"
//        minSdkVersion 21
//        targetSdkVersion 33
//        versionCode 178
//        versionName "4.42"
//        multiDexEnabled true
//        testInstrumentationRunner "androidx.test.runner.AndroidJUnitRunner"
//        resConfigs 'en', 'ar'
//    }
    compileSdk = Config.AppConfig.compileSdkVersion
    defaultConfig {
        applicationId = Config.AppConfig.appId
        minSdk = Config.AppConfig.minSdkVersion
        targetSdk = Config.AppConfig.compileSdkVersion
        versionCode = Config.AppConfig.versionCode
        versionName = Config.AppConfig.versionName
        testInstrumentationRunner = Config.AppConfig.testRunner
        resourceConfigurations.add("en")
        resourceConfigurations.add("ar")
    }


    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
            isShrinkResources = false
            proguardFiles(getDefaultProguardFile("proguard-android.txt"), "proguard-rules.pro")
            manifestPlaceholders["crashlyticsCollectionEnabled"] = "true"
            applicationVariants.all {
                outputs.all {
                    (this as BaseVariantOutputImpl).outputFileName =
                        "Shgardia_Courier_v${defaultConfig.versionName}.apk"
                }
            }
        }

        getByName("debug") {
            manifestPlaceholders["crashlyticsCollectionEnabled"] = "false"
            applicationVariants.all {
                outputs.all {
                    (this as BaseVariantOutputImpl).outputFileName =
                        "Shgardia_Courier_v${defaultConfig.versionName}.apk"
                }
            }
        }
    }


    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }

    kotlinOptions {
        jvmTarget = JavaVersion.VERSION_11.toString()
    }
    var QA: Int = 0

    flavorDimensions.add(Config.AppConfig.DeveloperFlavorDimension)

    productFlavors.all {
        QA = 0
        buildConfigField("int", "QA", "" + QA)
    }

    productFlavors {
        create(Config.AppConfig.DevDimension) {
            dimension = Config.AppConfig.DeveloperFlavorDimension
            QA = 0
            buildConfigField("int", "QA", "" + QA)

        }
        create(Config.AppConfig.StageDimension) {
            dimension = Config.AppConfig.DeveloperFlavorDimension
            QA = 1
            buildConfigField("int", "QA", "" + QA)
        }
        create(Config.AppConfig.ProdDimension) {
            dimension = Config.AppConfig.DeveloperFlavorDimension
            QA = 2
            buildConfigField("int", "QA", "" + QA)
        }

    }

    buildFeatures {
        dataBinding = true
        viewBinding = true
    }
    ndkVersion = Config.AppConfig.ndkVersion

    lint {
        abortOnError = false
    }
}

val devDebugImplementation by configurations.creating
val prodDebugImplementation by configurations.creating
val stageDebugImplementation by configurations.creating
val devReleaseImplementation by configurations.creating
val prodReleaseImplementation by configurations.creating
val stageReleaseImplementation by configurations.creating


//configurations {
//    devDebugImplementation
//    prodDebugImplementation
//    stageDebugImplementation
//    devReleaseImplementation
//    prodReleaseImplementation
//    stageReleaseImplementation
//}

dependencies {
    implementation(fileTree(mapOf("dir" to "libs", "include" to listOf("*.jar"))))

    //base
    val base_version = "75.208"
    val base = "com.github.Shgardi.ShgardiBase"
    val base_debug = base.plus(":debug")
    val base_release = base.plus(":release")
//    /*For Debug*/
//    debugImplementation(base_debug.plus(":$base_version"))
//    devDebugImplementation ("$base_debug:$base_version")
//    devReleaseImplementation ("$base_debug:$base_version")
//    prodDebugImplementation("$base_debug:$base_version")
//    stageDebugImplementation ("$base_debug:$base_version")
//    stageReleaseImplementation("$base_debug:$base_version")
//    /*For Deploy*/
//    prodReleaseImplementation ("$base_release:$base_version")
//    devDebugImplementation project(path: ':BaseStructure')

    /*baseStructure*/
    implementation(if(Config.localModules) project("path" to Config.LocalModules.baseStructure) else Config.RemoteModules.baseStructureDebug)
    /*baseCore*/
    implementation(if(Config.localModules) project("path" to Config.LocalModules.baseCore) else Config.RemoteModules.baseCore)
    /*libs_network*/
    implementation(if(Config.localModules) project("path" to Config.LocalModules.libs_network) else Config.RemoteModules.network)
    /*libs_imageSelector*/
    implementation(if(Config.localModules) project("path" to Config.LocalModules.libs_imageSelector) else Config.RemoteModules.imageSelector)
    /*libs_location*/
    implementation(if(Config.localModules) project("path" to Config.LocalModules.libs_location) else Config.RemoteModules.location)
    /*libs_socket*/
    implementation(if(Config.localModules) project("path" to Config.LocalModules.libs_socket) else Config.RemoteModules.socket)
    /*libs_polygons*/
    implementation(if(Config.localModules) project("path" to Config.LocalModules.libs_polygons) else Config.RemoteModules.polygons)
    /*libs_shgardiMap*/
    implementation(if(Config.localModules) project("path" to Config.LocalModules.libs_shgardiMap) else Config.RemoteModules.shgardiMap)
    /*libs_gms_hms*/
    implementation(if(Config.localModules) project("path" to Config.LocalModules.libs_gms_hms) else Config.RemoteModules.gms_hms)
    /*orderChat*/
    implementation(if(Config.localModules) project("path" to Config.LocalModules.features_OrderChatGroup) else Config.RemoteModules.orderChat)


    //=================Android component=====================
    implementation(Libraries.android_core)
    implementation(Libraries.CoreLibraries.appcompat)
    implementation(Libraries.CoreLibraries.material)
    implementation(Libraries.CoreLibraries.constraintlayout)
    implementation(Libraries.CoreLibraries.legacy_android)

    //=================Retrieving The ViewModel State With SavedStateHandle=================
    implementation(Libraries.lifecycle_viewmodel)
    implementation(Libraries.lifecycle_livedata)

    //=================test=================
    testImplementation(Libraries.junit)
    androidTestImplementation(Libraries.ext_junit)
    androidTestImplementation(Libraries.test_rules)
    androidTestImplementation(Libraries.test_espresso)
    androidTestImplementation(Libraries.test_uiautomator)
    androidTestImplementation(Libraries.test_intents)

    //=================firebase=====================
    implementation(platform(Libraries.CoreLibraries.firebase_bom))
    implementation(Libraries.CoreLibraries.firebase_core)
    implementation(Libraries.CoreLibraries.firebase_auth)
    implementation(Libraries.CoreLibraries.firebase_ui_auth)
    implementation(Libraries.CoreLibraries.firebase_crash)
    implementation(Libraries.CoreLibraries.firebase_database)
    implementation(Libraries.CoreLibraries.firebase_perf)
    implementation(Libraries.CoreLibraries.firebase_messaging)
    implementation(Libraries.CoreLibraries.firebase_links)
    implementation(Libraries.CoreLibraries.firebase_config)
    implementation(Libraries.CoreLibraries.firebase_crashlytics)
    implementation(Libraries.CoreLibraries.firebase_analytics)
    implementation(Libraries.CoreLibraries.firebase_inappmessaging)

    //=================navigation=====================
    api(Libraries.navigation_fragment)
    api(Libraries.navigation_ui)

    //=================Map Services=====================
    implementation(Libraries.services_location)
    implementation(Libraries.services_places)
    implementation(Libraries.map_utils)
    implementation(Libraries.android_map_services)
    implementation(Libraries.google_map_services)

    //=================Glide=====================
    implementation(Libraries.glide)

    //=================picasso=====================
    implementation(Libraries.picasso)

    //=================Gif Drawable=====================
    implementation(Libraries.gif_drawable)

    //=================Circle Imageview=====================
    implementation(Libraries.circleimageview)

    //=====================country code selector=====================
    implementation(Libraries.ccp)

    //=================image capture=================
    implementation(Libraries.CoreLibraries.easyImage)

    //=================image picker=================
    implementation(Libraries.CoreLibraries.image_picker)

    // =====================retrofit=====================
    implementation(Libraries.CoreLibraries.retrofit)
    implementation(Libraries.CoreLibraries.retrofit_converter_gson)
    implementation(Libraries.CoreLibraries.google_gson)
    implementation(Libraries.CoreLibraries.retrofit_coroutine_adapter)

    //=================RX=====================
    implementation(Libraries.CoreLibraries.rxjava2)
    implementation(Libraries.CoreLibraries.rxandroid)
    implementation(Libraries.CoreLibraries.rxjava2_adapter)

    //==============arch_lifecycle============
    implementation(Libraries.arch_lifecycle)

    //==============arch_lifecycle============
    implementation(Libraries.arch_lifecycle)


    //====================Convert Observable to LiveData===============
    implementation(Libraries.lifecycle_reactivestreams)

    //=================angads25=================
    implementation(Libraries.angads25)

    //=================expandable recyclerview=================
    implementation(Libraries.expandablerecyclerview)

    //===============Simple rating bar===================
    implementation(Libraries.simpleRatingBar)

    configurations.all {
        exclude(group = "com.android.support", module = "support-v13")
    }
    //=================shimmer=================
    implementation(Libraries.shimmer)

    //=================StepView=================
    implementation(Libraries.stepview)

    //=================Easy way location=================
    implementation(Libraries.easyWayLocation)

    //=================Google directions=====================
    api(Libraries.CoreLibraries.googleDirections)

    //=================Jsoup force update=================
    implementation(Libraries.jsoup)

    // =====================Coroutine=====================
    implementation(Libraries.CoreLibraries.kotlinx_coroutines)
    implementation(Libraries.CoreLibraries.kotlinx_android)

    //=================tutorial=================
    implementation(Libraries.paperonboarding)

    //=================animation=================
    implementation(Libraries.daimajia_easing)
    implementation(Libraries.daimajia_androidanimations)

    //=================RoundedImageView=================
    implementation(Libraries.roundedimageview)

    //=================ExitInterface support=================
    implementation(Libraries.exifinterface)

    //=================PhotoView=================
    implementation(Libraries.photoView)

    //=================Sliding Up Panel=================
    implementation(Libraries.slidinguppanel)

    //=================swipe to delete recyclerview=================
    implementation(Libraries.SwipeOpenItemTouchHelper)

    //=================counterfab=================
    implementation(Libraries.counterfab)

    //=================Groupie Recyclerview=================
    implementation(Libraries.lisawray_groupie)
    implementation(Libraries.lisawray_extensions)

    //=================segmented tab layout=================
    implementation(Libraries.SegmentedControl)

    //=================bubble layout=================
    implementation(Libraries.BubbleLayout)

    //=================sdp (scalable dp)=================
    implementation(Libraries.sdp)

    //=================sp size unit=================
    implementation(Libraries.ssp)

    //=================VectorChildFinder=================
    implementation(Libraries.VectorChildFinder)

    //=================timber=================
    implementation(Libraries.timber)

    //=====================multidex=====================
    implementation(Libraries.CoreLibraries.multidex)

    //=================google guava=================
    implementation(Libraries.google_guava)

    //================= huawei integration=================
    implementation(Libraries.hw_push)

    //=================Kotlin kts component=====================
    implementation(Libraries.fragment_ktx)
    implementation(Libraries.activity_ktx)

    //=================image badge=====================
    implementation(Libraries.nikartm_image)

    //=================Paging Library=================
    implementation(Libraries.paging_runtime)
    implementation(Libraries.paging_common)

    //=================grpc=================
    implementation(Libraries.grpc_okhttp)

    //=================intercom=================
    implementation(Libraries.intercom)

    //=================Data store=================
    implementation(Libraries.datastore_preferences)
    implementation(Libraries.datastore_preferences_core)
    implementation(Libraries.datastore_core)
    implementation(Libraries.datastore)

    //=================work=================
    implementation(Libraries.CoreLibraries.work)

    //=================Splash screen=================
    implementation(Libraries.splashscreen)
    //==============pie_chart================
    implementation(Libraries.pie_chart)

    //=================hilt=================
    implementation(Libraries.hilt_android)
    kapt(Libraries.hilt_compiler)
    //=================hilt Work=================
    implementation(Libraries.hilt_work)
    kapt(Libraries.hilt_compiler_work)

    //=================indicator=================
    implementation(Libraries.dotsindicator)

    //============== coil===============
    implementation(Libraries.kt_coil)
    implementation(Libraries.svg_coil)


}


repositories {
    mavenCentral()
}
