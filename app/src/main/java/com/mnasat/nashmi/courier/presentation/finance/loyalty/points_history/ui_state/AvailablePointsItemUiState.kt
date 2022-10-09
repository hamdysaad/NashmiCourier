package com.mnasat.nashmi.courier.presentation.finance.loyalty.points_history.ui_state

import android.content.Context
import android.view.View
import androidx.databinding.DataBindingUtil
import base.shgardi.basestructure.presentation.BaseUiState
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ItemEarnedPointBinding
import com.mnasat.nashmi.courier.domain.finance.loyalty.entity.points_history.PointHistoryItemModel
import com.mnasat.nashmi.courier.presentation.utiles.DateUtils

class AvailablePointsItemUiState(val pointHistoryItemModel: PointHistoryItemModel) : BaseUiState(),
    PointsHistoryListMainUiState {
    override fun getLayoutRes(): Int = R.layout.item_earned_point
    override fun bind(item: View?, position: Int, context: Context) {
        item ?: return
        val binding = DataBindingUtil.bind<ItemEarnedPointBinding>(item)
        binding?.uiState = this
    }

    override fun getId(): String = pointHistoryItemModel.orderId ?: ""

    fun orderValue(context: Context): String = pointHistoryItemModel.orderFinalTotal.toString()
        .plus(" ${context.resources.getString(R.string.sar)}")

    fun orderDate(): String =
        DateUtils.extractDateWithLang(
            currentDate = pointHistoryItemModel.createdAt ?: ""
        )
}