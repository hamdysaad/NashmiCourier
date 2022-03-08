package com.mnasat.nashmi.courier.presentation.premiumProgram.dialog

import android.content.Context
import com.mnasat.nashmi.courier.presentation.premiumProgram.adapter.GenericSelectionAdapter
import com.mnasat.nashmi.courier.presentation.premiumProgram.model.BaseRegion
import com.mnasat.nashmi.courier.presentation.premiumProgram.model.GuaranteeShift

class DialogShiftsSelection(context: Context) : BaseDialogSelection(context) {

    fun showDialog(
        list: List<GuaranteeShift>? = emptyList(),
        mCallback: ((GuaranteeShift) -> Unit)? = null
    ) {
        adapterRegions = GenericSelectionAdapter(list?.map { it.toItemSelection() }
            ?: emptyList()) { itemSelection ->
            list?.firstOrNull { it.timeFrom == itemSelection.id }
                ?.let { mCallback?.invoke(it) }
            dialog?.dismiss()
        }

        initAdapter()
    }


}