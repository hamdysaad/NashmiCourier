package com.mnasat.nashmi.courier.presentation.premiumProgram.model

import android.content.Context
import androidx.core.content.ContextCompat
import com.mnasat.nashmi.courier.R

class PremiumProgramState {
    var government: BaseRegion? = null
    var city: BaseRegion? = null
    var zone: BaseRegion? = null

    fun getGovernmentName(context: Context): String {
        if (government == null)
            return context.getString(R.string.government)

        return government?.name?.getLocalizedName() ?: context.getString(R.string.government)
    }


    fun getCityName(context: Context): String {
        if (city == null)
            return context.getString(R.string.city)

        return city?.name?.getLocalizedName() ?: context.getString(R.string.city)
    }

    fun getZoneName(context: Context): String {
        if (zone == null)
            return context.getString(R.string.zone)

        return zone?.name?.getLocalizedName() ?: context.getString(R.string.zone)
    }


    fun getGovernmentColor(context: Context) = getColor(context, government != null)

    fun getCityColor(context: Context) = getColor(context, city != null)

    fun getZoneColor(context: Context) = getColor(context, zone != null)

    private fun getColor(context: Context, isSelected: Boolean) =
        ContextCompat.getColor(context, if (isSelected) R.color.black else R.color.manatee)
}