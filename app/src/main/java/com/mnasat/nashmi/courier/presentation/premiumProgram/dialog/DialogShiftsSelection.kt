package com.mnasat.nashmi.courier.presentation.premiumProgram.dialog

import android.content.Context
import com.mnasat.nashmi.courier.presentation.premiumProgram.adapter.GenericSelectionAdapter
import com.mnasat.nashmi.courier.presentation.premiumProgram.adapter.HoursSelectionAdapter
import com.mnasat.nashmi.courier.presentation.premiumProgram.adapter.ItemSelection

class DialogShiftsSelection(context: Context) : BaseDialogSelection(context) {

    fun showDialog(
        list: List<String>? = emptyList(),
        mCallback: ((String) -> Unit)? = null
    ) {
        adapterRegions = HoursSelectionAdapter(list?.map { ItemSelection(it,it) }
            ?: emptyList()) { itemSelection ->
            list?.firstOrNull { it == itemSelection.id }
                ?.let { mCallback?.invoke(it) }
            dialog?.dismiss()
        }

        initAdapter()
    }


}