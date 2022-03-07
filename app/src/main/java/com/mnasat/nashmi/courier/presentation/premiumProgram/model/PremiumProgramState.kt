package com.mnasat.nashmi.courier.presentation.premiumProgram.model

import android.content.Context
import androidx.core.content.ContextCompat
import com.mnasat.nashmi.courier.R

class PremiumProgramState {
    var government: BaseRegion? = null
    var city: BaseRegion? = null

    fun getGovernmentName(context: Context): String {
        if (government?.name?.getLocalizedName()?.isEmpty() == true)
            return context.getString(R.string.government)

        return government?.name?.getLocalizedName() ?: context.getString(R.string.government)
    }
}