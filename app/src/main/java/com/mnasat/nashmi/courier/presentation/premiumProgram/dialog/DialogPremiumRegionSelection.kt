package com.mnasat.nashmi.courier.presentation.premiumProgram.dialog

import android.content.Context
import com.mnasat.nashmi.courier.presentation.premiumProgram.adapter.GenericSelectionAdapter
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.BaseRegion

class DialogPremiumRegionSelection(context: Context) : BaseDialogSelection(context) {

    fun showDialog(
        list: List<BaseRegion>? = emptyList(),
        mCallback: ((BaseRegion) -> Unit)? = null
    ) {
        adapterRegions = GenericSelectionAdapter(list?.map { it.toItemSelection() }
            ?: emptyList()) { itemSelection ->
            list?.firstOrNull { it.id == itemSelection.id.toIntOrNull() }
                ?.let { mCallback?.invoke(it) }
            dialog?.dismiss()
        }

        initAdapter()
    }


}