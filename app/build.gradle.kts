import com.android.build.gradle.internal.api.BaseVariantOutputImpl


//repositories {
//    maven (url = "artifactregistry://us-west2-maven.pkg.dev/gmp-artifacts/transportation")
//}

plugins {
    id(Config.Plugins.androidApplication)
    id(Config.Plugins.kotlinAndroid)
    id(Config.Plugins.kotlinKapt)
    id(Config.Plugins.google_services)
    id(Config.Plugins.crashlytics)
    id(Config.Plugins.agconnect)
    id(Config.Plugins.navigationSafeArgs)
    id(Config.Plugins.hilt)
    id(Config.Plugins.kotlin_parcelize)
    id(Config.Plugins.google_secrets)
    id("org.jetbrains.kotlin.android")
//    id(Config.Plugins.artifactregistry).version("2.1.5")
}

android {

    signingConfigs {
        getByName("debug") {
            storeFile = file("${project.rootDir}/app/debug_keystore.keystore")
            storePassword = "user_debug_keystore"
            keyAlias = "user_debug_keystore"
            keyPassword = "user_debug_keystore"
        }
    }

    compileSdk = Config.AppConfig.compileSdkVersion

    defaultConfig {
        multiDexEnabled = true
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

    /*baseStructure*/
    implementation(project("path" to Config.LocalModules.baseStructure))
    /*baseCore*/
    implementation(project("path" to Config.LocalModules.baseCore))
    /*libs_network*/
    implementation(project("path" to Config.LocalModules.baseNetwork))
    /*libs_imageSelector*/
    implementation(project("path" to Config.LocalModules.baseImageSelector))
    /*libs_location*/
    implementation(project("path" to Config.LocalModules.baseLocation))
    /*libs_socket*/
    implementation(project("path" to Config.LocalModules.baseSocket))
    /*libs_polygons*/
    implementation(project("path" to Config.LocalModules.basePolygons))
    /*libs_shgardiMap*/
    implementation(project("path" to Config.LocalModules.baseShgardiMap))
    /*libs_gms_hms*/
    implementation(project("path" to Config.LocalModules.baseGmsHms))
    /*orderChat*/
    implementation(project("path" to Config.LocalModules.baseFeature_orderChatGroup))
    /*notifications*/
    implementation(project("path" to Config.LocalModules.baseFeature_notifications))

    implementation(project("path" to Config.LocalModules.baseAuth))
    implementation(project("path" to Config.LocalModules.baseFeature_authentication))
    implementation(project("path" to Config.LocalModules.baseFeature_notifications))
    implementation(project("path" to Config.LocalModules.baseFeature_rating))
    implementation(project("path" to Config.LocalModules.baseFeature_compalint))
    implementation(project("path" to Config.LocalModules.FinanceModule.chargeWallet))
    implementation(project("path" to Config.LocalModules.FinanceModule.wallet))
    implementation(project("path" to Config.LocalModules.FinanceModule.walletLibrary))
    implementation(project("path" to Config.LocalModules.intro))
    implementation(project("path" to Config.LocalModules.payment))
    implementation(project(path = Config.LocalModules.generalConfig))
    implementation(project(path = Config.LocalModules.baseFeature_donation))
    implementation(project(path = Config.LocalModules.baseNavigation))
    implementation(project(path = Config.LocalModules.baseFeature_photoViewer))
    implementation(project(path = Config.LocalModules.feature_talqa))
    implementation(project(path = Config.LocalModules.baseFeature_recipient_info))


    implementation(project(path = Config.LocalModules.shgardi_logger))


    //=================Android component=====================
    implementation(Libraries.android_core)
    implementation(Libraries.appcompat)
    implementation(Libraries.material)
    implementation(Libraries.constraintlayout)
    implementation(Libraries.legacy_android)

    //=================Retrieving The ViewModel State With SavedStateHandle=================
    implementation(Libraries.lifecycle_viewmodel)
    implementation(Libraries.lifecycle_livedata)
    implementation(Libraries.fragment_ktx)

    //=================test=================
    testImplementation(Libraries.junit)
    androidTestImplementation(Libraries.ext_junit)
    androidTestImplementation(Libraries.test_rules)
    androidTestImplementation(Libraries.test_espresso)
    androidTestImplementation(Libraries.test_uiautomator)
    androidTestImplementation(Libraries.test_intents)

    //=================firebase=====================
    implementation(platform(Libraries.firebase_bom))
    implementation(Libraries.firebase_core)
    implementation(Libraries.firebase_auth)
//    implementation(Libraries.firebase_ui_auth)
//    implementation(Libraries.firebase_crash)
    implementation(Libraries.firebase_database)
    implementation(Libraries.firebase_perf)
    implementation(Libraries.firebase_links)
    implementation(Libraries.firebase_config)
    implementation(Libraries.firebase_crashlytics)
    implementation(Libraries.firebase_analytics)
    implementation(Libraries.firebase_inappmessaging)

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
    implementation(Libraries.easyImage)

    // =====================retrofit=====================
    implementation(Libraries.retrofit)
    implementation(Libraries.retrofit_converter_gson)
    implementation(Libraries.google_gson)
    implementation(Libraries.retrofit_coroutine_adapter)

    //=================RX=====================
    implementation(Libraries.rxjava2)
    implementation(Libraries.rxandroid)
    implementation(Libraries.rxjava2_adapter)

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
    api(Libraries.googleDirections)

    //=================Jsoup force update=================
    implementation(Libraries.jsoup)

    // =====================Coroutine=====================
    implementation(Libraries.kotlinx_coroutines)
    implementation(Libraries.kotlinx_android)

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
    implementation(Libraries.multidex)
    implementation(Libraries.multidex_support)


    //=================google guava=================
    implementation("com.google.guava:guava"){
        version {
            strictly("29.0-android")
        }
    }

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
    implementation(Libraries.work)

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

    //============== odrd===============
//    implementation(files("libs/jetified-cronet-fallback-69.3497.100.jar"))
//    implementation(files("libs/jetified-cronet-common-69.3497.100.jar"))
//    implementation(files("libs/jetified-cronet-api-72.3626.96.jar"))
//    implementation(files("libs/mediarouter-1.0.0.aar"))
//    implementation(files("libs/jetified-navsdk-4.1.3.aar"))
//    implementation(files("libs/jetified-transportation-driver-4.3.0.aar"))

//    implementation(Libraries.transportation_drive)
//    implementation(Libraries.navsdk)

    implementation(Libraries.checker)
    implementation(Libraries.joda)
    implementation(Libraries.guava)
    implementation(Libraries.datatransport_api)
    implementation(Libraries.datatransport_back_cct)
    implementation(Libraries.datatransport_run_time)
    implementation(Libraries.places)
    implementation("io.github.chaosleung:pinview:1.4.4")


}


//repositories {
//    mavenCentral()
//
//    configurations {
//        all {
//            exclude(group = "com.google.android.gms", module = "play-services-maps")
//        }
//    }
//}
