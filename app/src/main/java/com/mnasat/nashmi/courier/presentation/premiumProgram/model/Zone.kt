package com.mnasat.nashmi.courier.presentation.premiumProgram.model

import android.content.Context
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.data.remote.configrations.AppBaseResponse


class GetZonesResponse(
    val response: List<Zone>
) : AppBaseResponse()

class Zone : BaseRegion() {
    override val titleRes: Int
        get() = R.string.zone

    val maxHours: Int? = null
    val minHours: Int? = null

    fun getMinStr(context: Context): String {
        if (minHours == null) return ""
        return context.getString(R.string.minimum_hours).plus(" ").plus(minHours)
    }

    fun getMaxStr(context: Context): String {
        if (maxHours == null) return ""
        return context.getString(R.string.maximum_hours).plus(" ").plus(maxHours)
    }

}

