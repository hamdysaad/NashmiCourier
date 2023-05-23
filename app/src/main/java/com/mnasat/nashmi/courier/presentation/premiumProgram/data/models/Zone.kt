package com.mnasat.nashmi.courier.presentation.premiumProgram.data.models

import android.content.Context
import android.view.View
import com.shgardi.basecore.data.utils.images.imageLogisticsUrl
import com.mnasat.nashmi.courier.R

class Zone : BaseRegion() {
    override val titleRes: Int
        get() = R.string.zone

    val maxHours: Int? = null
    val minHours: Int? = null
    var mapImage: String? = null

    fun getMinStr(context: Context): String {
        if (minHours == null) return ""
        return context.getString(R.string.minimum_hours).plus(" ").plus(minHours)
    }

    fun getMaxStr(context: Context): String {
        if (maxHours == null) return ""
        return context.getString(R.string.maximum_hours).plus(" ").plus(maxHours)
    }

    fun getStaticMapImg(): String {
        if (mapImage.isNullOrEmpty())
            mapImage =
                "ZoneMapImage/e9ec88b5-dc24-4303-9e0b-8b4de65da79a_2022-03-16_04-23-48-PM.jpg"
        return imageLogisticsUrl.plus(mapImage)
    }

}