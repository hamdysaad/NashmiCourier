package com.shgardi.courier.talqa.runningshift.uistate

import android.content.Context
import androidx.core.content.ContextCompat
import com.shgardi.courier.talqa.R

internal data class ZoneUiState(
    val isInZone: Boolean,
    val zoneName: String,
){

    fun getZoneStatus(context: Context): String{
        return if (isInZone) context.getString(R.string.label_in_zone) else context.getString(R.string.label_out_of_zone)
    }

    fun getZoneStatusColor(context: Context): Int {
        return ContextCompat.getColor(context, if (isInZone)R.color.medium_sea_green else R.color.sun_set)
    }


}
