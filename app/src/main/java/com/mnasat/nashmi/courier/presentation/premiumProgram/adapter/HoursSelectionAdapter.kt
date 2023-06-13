package com.mnasat.nashmi.courier.presentation.premiumProgram.adapter

import com.mnasat.nashmi.courier.presentation.premiumProgram.repo.to12Hour


class HoursSelectionAdapter(
    items: List<ItemSelection> = listOf(),
    mCallback: ((ItemSelection) -> Unit)? = null
) : GenericSelectionAdapter(items, mCallback) {

    override fun getItemName(item: ItemSelection) = item.name.to12Hour()
}