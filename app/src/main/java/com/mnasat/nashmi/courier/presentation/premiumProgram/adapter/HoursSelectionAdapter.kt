package com.mnasat.nashmi.courier.presentation.premiumProgram.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.premiumProgram.to12Hour
import kotlinx.android.synthetic.main.item_final_regions.view.*


class HoursSelectionAdapter(
    items: List<ItemSelection> = listOf(),
    mCallback: ((ItemSelection) -> Unit)? = null
) : GenericSelectionAdapter(items, mCallback) {

    override fun getItemName(item: ItemSelection)=item.name.to12Hour()
}