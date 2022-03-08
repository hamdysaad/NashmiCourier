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

    val maxHours: Int = 0
    val minHours: Int = 0

    fun getMinStr(context: Context): String {
        return context.getString(R.string.minimum_hours).plus(" ").plus(minHours)
    }

    fun getMaxStr(context: Context): String {
        return context.getString(R.string.minimum_hours).plus(" ").plus(maxHours)
    }

}

