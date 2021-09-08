package com.mnasat.nashmi.courier.presentation.utiles

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import com.huawei.agconnect.config.AGConnectServicesConfig
import com.mnasat.nashmi.courier.BuildConfig

object AppUtils {

    fun goToMarket(activity: Activity?) {
        try {
            val uri = Uri.parse("market://details?id=" + activity?.packageName + "")
            val goMarket = Intent(Intent.ACTION_VIEW, uri)
            activity?.startActivity(goMarket)
        } catch (e: ActivityNotFoundException) {
            val uri =
                Uri.parse("https://play.google.com/store/apps/details?id=" + activity?.packageName + "")
            val goMarket = Intent(Intent.ACTION_VIEW, uri)
            activity?.startActivity(goMarket)
        }
    }

    fun goToAppGallery(activity: Activity?) {
        try {
            val uri = Uri.parse("appmarket://details?id=" + activity?.packageName + "")
            val goMarket = Intent(Intent.ACTION_VIEW, uri)
            activity?.startActivity(goMarket)
        } catch (e: ActivityNotFoundException) {
            val appId = AGConnectServicesConfig.fromContext(activity).getString("client/app_id")

            val uri =
                Uri.parse("https://appgallery.cloud.huawei.com/marketshare/app/C$appId")
            val goMarket = Intent(Intent.ACTION_VIEW, uri)
            activity?.startActivity(goMarket)
        }
    }


    fun shareApp(activity: Activity) {
        try {
            val shareIntent = Intent(Intent.ACTION_SEND)
            shareIntent.type = "text/plain"
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "My application name")
            var shareMessage = "\nLet me recommend you this application\n\n"
            shareMessage =
                shareMessage + "https://play.google.com/store/apps/details?id=" + BuildConfig.APPLICATION_ID + "\n\n"
            shareIntent.putExtra(Intent.EXTRA_TEXT, shareMessage)
            activity.startActivity(Intent.createChooser(shareIntent, "choose one"))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun shareAppHms(activity: Activity) {
        try {
            val shareIntent = Intent(Intent.ACTION_SEND)
            shareIntent.type = "text/plain"
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "My application name")
            var shareMessage = "\nLet me recommend you this application\n\n"
            val appId = AGConnectServicesConfig.fromContext(activity).getString("client/app_id")
            val uri =
                Uri.parse("https://appgallery.cloud.huawei.com/marketshare/app/C$appId")
            shareMessage = shareMessage + uri + "\n\n"
            shareIntent.putExtra(Intent.EXTRA_TEXT, shareMessage)
            activity.startActivity(Intent.createChooser(shareIntent, "choose one"))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

}