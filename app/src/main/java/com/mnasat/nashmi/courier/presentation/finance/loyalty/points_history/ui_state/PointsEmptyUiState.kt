package com.mnasat.nashmi.courier.presentation.finance.loyalty.points_history.ui_state

import android.content.Context
import android.view.View
import androidx.databinding.DataBindingUtil
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ItemEmptyPointsBinding
import com.mnasat.nashmi.courier.domain.finance.loyalty.entity.HistoryPointsTypes

class PointsEmptyUiState(val historyType: Int) : PointsHistoryListMainUiState {

    override fun getLayoutRes(): Int = R.layout.item_empty_points

    override fun bind(item: View?, position: Int, context: Context) {
        item ?: return
        val binding = DataBindingUtil.bind<ItemEmptyPointsBinding>(item)
        binding?.uiState = this
    }

    override fun getId(): String = ""

    override fun getTotalPoints(): String = ""

    fun emptyPointsTitle(context: Context): String = when (historyType) {
        HistoryPointsTypes.EARNED -> context.getString(R.string.emptyAvailablePointsTitle)
        HistoryPointsTypes.USED -> context.getString(R.string.emptyUsedPointsTitle)
        else -> context.getString(R.string.emptyExpiredPointsTitle)
    }

    fun emptyPointsBody(context: Context): String {
        return context.getString(R.string.emptyAvailablePointsTitle)
    }
}


