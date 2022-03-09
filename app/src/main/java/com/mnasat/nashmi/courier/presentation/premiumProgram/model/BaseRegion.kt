package com.mnasat.nashmi.courier.presentation.premiumProgram.model

import android.content.Context
import com.mnasat.nashmi.courier.presentation.premiumProgram.adapter.ItemSelection
import com.mnasat.nashmi.courier.presentation.utiles.ARABIC_SAUDIA
import com.mnasat.nashmi.courier.presentation.utiles.getAppLanguage

abstract class BaseRegion(
    val id: Int? = 0,
    val name: Name = Name(),
) {
    abstract val titleRes: Int

    fun toItemSelection(): ItemSelection {
        return ItemSelection(id.toString(), name.getLocalizedName())
    }
}
