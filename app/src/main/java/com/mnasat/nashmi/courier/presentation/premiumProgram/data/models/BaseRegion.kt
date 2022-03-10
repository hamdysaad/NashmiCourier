package com.mnasat.nashmi.courier.presentation.premiumProgram.data.models

import com.mnasat.nashmi.courier.presentation.premiumProgram.adapter.ItemSelection

abstract class BaseRegion(
    val id: Int? = 0,
    val name: Name = Name(),
) {
    abstract val titleRes: Int

    fun toItemSelection(): ItemSelection {
        return ItemSelection(id.toString(), name.getLocalizedName())
    }
}
