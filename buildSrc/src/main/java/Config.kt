object Config {

    const val localModules = true

    object AppConfig {
        const val appId = "com.mnasat.nashmi.courier"
        const val compileSdkVersion = 33
        const val minSdkVersion = 21
        const val ndkVersion = "23.1.7779620"
        const val versionCode = 178
        const val versionName = "4.42"
        const val testRunner = "androidx.test.runner.AndroidJUnitRunner"
        const val consumerProguardFiles = "consumer-rules.pro"
        const val DeveloperFlavorDimension = "developer"
        const val DevDimension = "dev"
        const val StageDimension = "stage"
        const val ProdDimension = "prod"
    }

    object BaseConfig {

        private const val base_version = ":75.245"
        private const val base = "com.github.Shgardi.ShgardiBase:base"
        const val network = "com.github.Shgardi.ShgardiBase:network:75.237"
        const val location = "com.github.Shgardi.ShgardiBase:location:75.237"
        const val shgardiMap = "com.github.Shgardi.ShgardiBase:shgardimap:75.237"
        const val polygons = "com.github.Shgardi.ShgardiBase:polygons:75.238"
        const val gmsLocation = "com.github.Shgardi.ShgardiBase:gms_location:75.238"
        const val gmsMap = "com.github.Shgardi.ShgardiBase:gms_map:75.238"
        const val hmsLocation = "com.github.Shgardi.ShgardiBase:hms_location:75.238"
        const val hmsMap = "com.github.Shgardi.ShgardiBase:hms_map:75.238"
        const val hmsPolygons = "com.github.Shgardi.ShgardiBase:hms_polygons:75.238"
        const val gmsPolygons = "com.github.Shgardi.ShgardiBase:gms_polygons:75.238"
        const val imageSelector = "com.github.Shgardi.ShgardiBase:image_selector:75.237"
        const val gms_hms = "com.github.Shgardi.ShgardiBase:gms_hms:75.237"
        const val gmsHmsLocation = "com.github.Shgardi.ShgardiBase:gms_hms_location:75.243"
        const val socket = "com.github.Shgardi.ShgardiBase:socket:75.243"
        const val orderChat = "com.github.Shgardi.ShgardiBase:order-chat:75.244"
        const val baseStructureDebug = base.plus("-debug").plus(base_version)
//        const val baseStructureDebug = base.plus("-release").plus(base_version)

    }

    object Dependencies {
        const val jitPackURL = "https://jitpack.io"
        const val huwawiPackUrl = "https://developer.huawei.com/repo/"
        const val snapshots = "https://oss.sonatype.org/content/repositories/snapshots"
        const val braze_SDK = "https://appboy.github.io/appboy-android-sdk/sdk"
        const val gradleVersion = "com.android.tools.build:gradle:${Versions.gradleVersion}"
        const val appGalleryConnect = "com.huawei.agconnect:agcp:${Versions.appGalleryConnect}"
        const val kotlin = "org.jetbrains.kotlin:kotlin-gradle-plugin:${Versions.kotlin}"
        const val navigationSafeArgs = "androidx.navigation:navigation-safe-args-gradle-plugin:${Versions.androidNavigation}"
        const val hilt = "com.google.dagger:hilt-android-gradle-plugin:${Versions.hiltVersion}"
        const val google_services = "com.google.gms:google-services:${Versions.google_services}"
        const val crashlytics = "com.google.firebase:firebase-crashlytics-gradle:${Versions.crashlytics}"
        const val app_distribution = "com.google.firebase:firebase-appdistribution-gradle:${Versions.app_distribution}"
        const val google_secrets = "com.google.android.libraries.mapsplatform.secrets-gradle-plugin:secrets-gradle-plugin:${Versions.google_secrets}"
    }

    object Plugins {
        const val jetbrainskotlinAndroid = "org.jetbrains.kotlin.android"
        const val androidApplication = "com.android.application"
        const val androidLibrary = "com.android.library"
        const val kotlinAndroid = "kotlin-android"
        const val kotlinKapt = "kotlin-kapt"
        const val kotlin_extensions = "kotlin-android-extensions"
        const val crashlytics = "com.google.firebase.crashlytics"
        const val google_services = "com.google.gms.google-services"
        const val agconnect = "com.huawei.agconnect"
        const val app_distribution = "com.google.firebase.appdistribution"
        const val navigationSafeArgs = "androidx.navigation.safeargs"
        const val kotlin_parcelize = "kotlin-parcelize"
        const val hilt = "dagger.hilt.android.plugin"
        const val google_secrets = "com.google.android.libraries.mapsplatform.secrets-gradle-plugin"
        const val maven_publish = "maven-publish"
        const val checkDependencyUpdates = "name.remal.check-dependency-updates"

    }

    object PackagingOptions {
        val excludeResources: MutableList<String> = mutableListOf<String>().apply {
            this.add("/META-INF/{AL2.0,LGPL2.1}")
            this.add("META-INF/DEPENDENCIES")
            this.add("META-INF/LICENSE")
            this.add("META-INF/NOTICE")
            this.add("META-INF/NOTICE.txt")
            this.add("META-INF/notice.txt")
            this.add("META-INF/ASL2.0")
        }
        val jniPickFirsts: MutableList<String> = mutableListOf<String>().apply {
            this.add("lib/armeabi-v7a/libassmidi.so")
            this.add("lib/x86/libassmidi.so")
        }

    }

    object Modules {
        const val core = ":core"
        const val drop_off = ":Dropoff"
        const val lib_drop_off = ":Lib:Dropoff"
        const val normal_order = ":NormalOrder"
    }

    object NameSpaces {
        const val lib_drop_off_name_space = "shgardi.dropofflib"
        const val normal_order_name_space = "shgardi.normal_order"
    }

    object LocalModules {
        const val app = ":app"
        const val baseStructure = ":BaseStructure"

        //Libs
        const val baseCore = ":baseLibs:baseCore"
        const val baseImageSelector = ":baseLibs:ImageSelector"
        const val baseLocation = ":baseLibs:location"
        const val baseGmsHms = ":baseLibs:gms_hms"
        const val baseShgardiMap = ":baseLibs:shgardiMap"
        const val basePolygons = ":baseLibs:polygons"
        const val baseNetwork = ":baseLibs:network"
        const val baseSocket = ":baseLibs:socket"
        const val baseIntercom = ":baseLibs:intercom"

        //Base features
        const val baseFeature_orderChatGroup = ":baseFeatures:OrderChatGroup"
    }

    object RemoteModules {

        private const val base_version = ":75.245"
        private const val base = "com.github.Shgardi.ShgardiBase:base"

        const val network = "com.github.Shgardi.ShgardiBase:network:75.237"
        const val location = "com.github.Shgardi.ShgardiBase:location:75.237"
        const val shgardiMap = "com.github.Shgardi.ShgardiBase:shgardimap:75.237"
        const val polygons = "com.github.Shgardi.ShgardiBase:polygons:75.238"
        const val gmsLocation = "com.github.Shgardi.ShgardiBase:gms_location:75.238"
        const val gmsMap = "com.github.Shgardi.ShgardiBase:gms_map:75.238"
        const val hmsLocation = "com.github.Shgardi.ShgardiBase:hms_location:75.238"
        const val hmsMap = "com.github.Shgardi.ShgardiBase:hms_map:75.238"
        const val hmsPolygons = "com.github.Shgardi.ShgardiBase:hms_polygons:75.238"
        const val gmsPolygons = "com.github.Shgardi.ShgardiBase:gms_polygons:75.238"
        const val imageSelector = "com.github.Shgardi.ShgardiBase:image_selector:75.237"
        const val gms_hms = "com.github.Shgardi.ShgardiBase:gms_hms:75.237"
        const val gmsHmsLocation = "com.github.Shgardi.ShgardiBase:gms_hms_location:75.243"
        const val socket = "com.github.Shgardi.ShgardiBase:socket:75.243"
        const val orderChat = "com.github.Shgardi.ShgardiBase:order-chat:75.244"
        const val baseCore = "com.github.Shgardi.ShgardiBase:base-core:75.252"
        const val baseStructureDebug = base.plus("-debug").plus(base_version)
        //        const val baseStructureDebug = base.plus("-release").plus(base_version
        const val baseIntercom = "TODO"
        const val libs_gms_hms = "TODO"
    }
}