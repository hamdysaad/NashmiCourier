package com.mnasat.nashmi.courier

import android.app.Activity
import base.shgardi.basestructure.huawei.HmsGmsUtil
import com.mnasat.nashmi.courier.presentation.utiles.AppUtils

object AppStoreUtils {

    fun handleRateApp(activity: Activity) {
        if (HmsGmsUtil.isHmsAvailable(activity))
            AppUtils.goToAppGallery(activity)
        else AppUtils.goToMarket(activity)
    }

    fun handleShareApp(activity: Activity) {
        if (HmsGmsUtil.isHmsAvailable(activity))
            AppUtils.shareAppHms(activity)
        else AppUtils.shareApp(activity)
    }

}