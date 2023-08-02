package com.shgardi.courier.talqa.presentation.statistics

import androidx.lifecycle.viewModelScope
import com.shgardi.base.utils.datetime.DateFormats
import com.shgardi.base.utils.datetime.DateTimeUtils
import com.shgardi.basecore.App.Companion.context
import com.shgardi.basecore.presentation.bases.BaseViewModel
import com.shgardi.courier.talqa.R
import com.shgardi.courier.talqa.domain.GetTalqaStatisticsUseCase
import com.shgardi.network.Status
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TalqaStatisticsViewModel @Inject constructor(
    private val getTalqaStatisticsUseCase: GetTalqaStatisticsUseCase
) : BaseViewModel<TalqaStatisticsUiState>() {


    override fun state(): kotlinx.coroutines.flow.Flow<TalqaStatisticsUiState> {
        return state.filterIsInstance()
    }

    fun getStatistics(shiftId: Int) {
        viewModelScope.launch {
            triggerLoadingState()
            val response = getTalqaStatisticsUseCase.invoke(shiftId)
            if (response.status == Status.SUCCESS) {
                triggerUiState(
                    TalqaStatisticsUiState(
                        date = DateTimeUtils.format(
                            response.data?.response?.timeFrom ?: 0, DateFormats.MMM_dd_yyyy
                        ),
                        earnToday = response.data?.response?.actualAchievementInDay?.toInt() ?: 0,
                        hoursByNumbers = response.data?.response?.actualStayInTimeHours?.toInt()
                            ?: 0,
                        dayPrice = response.data?.response?.dayPrice?.toInt() ?: 0,
                        hoursByBersntage = response.data?.response?.percentageOfStainingTime?.toInt()
                            ?: 0,
                        bonus = response.data?.response?.bonus.toString(),
                        numberOfAcceptedOrder = response.data?.response?.acceptedOrders ?: 0,
                        totalOrders = response.data?.response?.totalOrder ?: 0,
                        deliveredOrders = response.data?.response?.acceptedOrders ?: 0,
                        shiftCap = response.data?.response?.dayPrice.toString(),
                        deliveryFee = response.data?.response?.deliveryFees.toString(),
                        rejectedOrders = response.data?.response?.rejectedOrderDeduction.toString(),
                        openingDeduction = response.data?.response?.stayInTimeDeduction.toString(),
                        penaltiesAmount = response.data?.response?.penaltiesAmount.toString(),
                        penaltiesCount = response.data?.response?.penaltiesCount.toString(),
                        penaltiesPercentage = response.data?.response?.penaltiesPercentage?.toInt() ?: 0
                    )
                )
            }
        }
    }
}
