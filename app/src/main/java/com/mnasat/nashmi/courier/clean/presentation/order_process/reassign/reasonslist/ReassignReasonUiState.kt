package com.mnasat.nashmi.courier.clean.presentation.order_process.reassign.reasonslist

import com.shgardi.basecore.presentation.bases.BaseUiState

data class ReassignReasonUiState(
    val list: List<Reason> = emptyList()
) : BaseUiState() {

    data class Reason(
        val id: String, val name: String, var selected: Boolean = false
    )

}