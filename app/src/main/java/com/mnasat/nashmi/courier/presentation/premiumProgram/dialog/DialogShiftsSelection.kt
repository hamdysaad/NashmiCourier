package com.mnasat.nashmi.courier.presentation.premiumProgram.dialog

import android.content.Context
import com.mnasat.nashmi.courier.presentation.premiumProgram.adapter.GenericSelectionAdapter
import com.mnasat.nashmi.courier.presentation.premiumProgram.adapter.ItemSelection
import com.mnasat.nashmi.courier.presentation.premiumProgram.model.BaseRegion
import com.mnasat.nashmi.courier.presentation.premiumProgram.model.GuaranteeShift

class DialogShiftsSelection(context: Context) : BaseDialogSelection(context) {

    fun showDialog(
        list: List<String>? = emptyList(),
        mCallback: ((String) -> Unit)? = null
    ) {
        adapterRegions = GenericSelectionAdapter(list?.map { ItemSelection(it,it) }
            ?: emptyList()) { itemSelection ->
            list?.firstOrNull { it == itemSelection.id }
                ?.let { mCallback?.invoke(it) }
            dialog?.dismiss()
        }

        initAdapter()
    }


}