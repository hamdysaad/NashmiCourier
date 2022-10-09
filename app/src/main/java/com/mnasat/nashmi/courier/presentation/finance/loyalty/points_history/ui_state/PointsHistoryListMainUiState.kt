package com.mnasat.nashmi.courier.presentation.finance.loyalty.points_history.ui_state

import android.content.Context
import android.view.View

interface PointsHistoryListMainUiState {
    fun getLayoutRes(): Int
    fun bind(item: View?, position: Int, context: Context)
    fun getId(): String
    fun getTotalPoints(): String = "0"
}