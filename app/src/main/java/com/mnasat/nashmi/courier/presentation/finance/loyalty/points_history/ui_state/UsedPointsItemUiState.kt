package com.mnasat.nashmi.courier.presentation.finance.loyalty.points_history.ui_state

import android.content.Context
import android.view.View
import androidx.databinding.DataBindingUtil
import com.shgardi.basecore.presentation.bases.BaseUiState
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ItemRedeemedPointBinding
import com.mnasat.nashmi.courier.domain.finance.loyalty.entity.points_history.PointHistoryItemModel
import com.mnasat.nashmi.courier.domain.finance.loyalty.entity.redeempoint.RedeemOptionsType
import com.mnasat.nashmi.courier.presentation.utiles.DateUtils

class UsedPointsItemUiState(val pointHistoryItemModel: PointHistoryItemModel) : BaseUiState(),
    PointsHistoryListMainUiState {
    override fun getLayoutRes(): Int = R.layout.item_redeemed_point
    override fun bind(item: View?, position: Int, context: Context) {
        item ?: return
        val binding = DataBindingUtil.bind<ItemRedeemedPointBinding>(item)
        binding?.uiState = this
    }

    override fun getId(): String = pointHistoryItemModel.createdAt ?: ""
    override fun getTotalPoints(): String =
        pointHistoryItemModel.totalPoints.toString().takeIf { true } ?: "0"

    fun orderValue(context: Context): String = pointHistoryItemModel.orderFinalTotal.toString()
        .plus(" ${context.resources.getString(R.string.sar)}")

    fun points(context: Context): String =
        "(${pointHistoryItemModel.pointsCount} ${context.resources.getString(R.string.pts)})"

    fun orderDate(): String =
        DateUtils.extractDateWithLang(
            currentDate = pointHistoryItemModel.createdAt ?: ""
        )
    fun redeemType(context: Context): String =
        if (pointHistoryItemModel.redeemType == RedeemOptionsType.CASH) context.getString(R.string.cash) else context.getString(R.string.copoun)
}