include (":app")
include (":BaseModules:BaseStructure")
include (":BaseModules:baseLibs:ImageSelector")
include (":BaseModules:baseLibs:location")
include (":BaseModules:baseLibs:gms_hms")
include (":BaseModules:baseLibs:shgardiMap")
include (":BaseModules:baseLibs:polygons")
include (":BaseModules:baseLibs:network")
include (":BaseModules:baseFeatures:OrderChatGroup")
include (":BaseModules:baseLibs:socket")
include (":BaseModules:baseLibs:baseCore")
include (":BaseModules:baseLibs:intercom")

include (":BaseModules:baseLibs:payment")
include(":BaseModules:baseFeatures:wallet:walletTransactions")
include(":features:wallet")
//include(":features:withDraw")
include(":BaseModules:baseLibs:wallet")
include(":BaseModules:baseFeatures:wallet:chargeWalletWithCode")
include(":BaseModules:baseFeatures:wallet:ChargeWallet")
include(":BaseModules:baseLibs:auth")
include(":BaseModules:baseFeatures:notifications")
include(":BaseModules:baseFeatures:Authentication")
include(":BaseModules:baseFeatures:Rating")
include(":BaseModules:baseFeatures:complaint")
include(":features:Intro")
include (":BaseModules:baseLibs:generalConfig")
include(":BaseModules:baseFeatures:donation")
include(":BaseModules:baseFeatures:wallet:SavedCards")
include(":BaseModules:baseLibs:donationLib")
include(":BaseModules:baseLibs:BaseNavigation")
include(":BaseModules:baseFeatures:PhotoViewer")
include(":BaseModules:baseFeatures:recipient_info")

include(":features:Talqa")
include(":BaseModules:baseLibs:Utils")
include(":BaseModules:baseLibs:hyper_pay_arr")
include(":BaseModules:baseLibs:ShgardiLogger")
include(":BaseModules:baseLibs:hyperpaySdkLib")
include(":BaseModules:baseLibs:hypersdkdebug")
include(":BaseModules:baseLibs:hypersdkdeploy")



pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
        // Configure the Maven repository address for the HMS Core SDK.
        maven(url = "https://developer.huawei.com/repo/")
        maven {
            url = uri( "https://jitpack.io")
            credentials {
                username = "jp_g0om13tkheigjojbakuop6878r"
            }
        }
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven(url = "https://jitpack.io")
        maven {
            url = uri("https://jitpack.io")
            credentials {
                username = "jp_g0om13tkheigjojbakuop6878r"
            }
        }
        // Configure the Maven repository address for the HMS Core SDK.
        maven(url = "https://developer.huawei.com/repo/")
        maven(url = "https://oss.sonatype.org/content/repositories/snapshots")

        // Configure the Maven for the braze SDK.
        maven(url = "https://appboy.github.io/appboy-android-sdk/sdk")

        flatDir {
            dirs("libs")
        }
    }
}

