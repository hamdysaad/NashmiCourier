package com.mnasat.nashmi.courier.presentation.reward

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import base.shgardi.basestructure.base.authentication.ProfilePref
import base.shgardi.basestructure.data_layer.DataLayerError
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.remote.deferred.CallDeferedDataLayer
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.base.signalr.CourierSignalRService
import com.mnasat.nashmi.courier.data.local.prefrences.UserSettingPrefs
import com.mnasat.nashmi.courier.domain.models.responses.CourierRewardItem
import com.mnasat.nashmi.courier.domain.models.responses.GetRewardProgressResponse
import com.mnasat.nashmi.courier.domain.models.responses.GetRewardsListResponse
import com.mnasat.nashmi.courier.domain.usecases.rewards.GetCourierRewardProgress
import com.mnasat.nashmi.courier.domain.usecases.rewards.GetCourierRewardsUseCase
import com.mnasat.nashmi.courier.presentation.base.BaseViewModel
import com.mnasat.nashmi.courier.presentation.models.rewards.CourierRewardItemUiState
import com.mnasat.nashmi.courier.presentation.utiles.DateUtils
import com.mnasat.nashmi.courier.presentation.utiles.OrderStateEnum
import com.mnasat.nashmi.courier.presentation.utiles.SingleLiveEvent
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import retrofit2.Response

class RewardViewModel(
    private val rewardsUseCaseUseCase: GetCourierRewardsUseCase,
    val rewardProgress: GetCourierRewardProgress,
    val signalRService: CourierSignalRService,
    val profile: ProfilePref
) : BaseViewModel() {


    val rewardsListLiveData = SingleLiveEvent<Resource<List<CourierRewardItem>>>()
    val rewardProgressLiveData = MutableLiveData<CourierRewardItem>()

    val rewardListFlowState =
        MutableStateFlow<Resource<List<CourierRewardItemUiState>>>(Resource.empty())

    init {
        viewModelScope.launch {
            signalRService.orderStatusUpdated.asSharedFlow().collect {
                if (it.data?.orderStatus == OrderStateEnum.DELIVERED.status)
                    getRewardProgress()
            }
        }
    }

    fun getRewardsList() {
            rewardsUseCaseUseCase.invoke(Dispatchers.IO).onEach {
                rewardListFlowState.emit(it)
            }.launchIn(viewModelScope)

//        rewardsListLiveData.postValue(Resource.loading(null))
//        object : CallDeferedDataLayer<GetRewardsListResponse?>() {
//            override fun fetchData(): Deferred<Response<GetRewardsListResponse?>> {
//                return rewardsUseCaseUseCase.invoke()
//            }
//
//            override fun onError(messageError: DataLayerError) {
//                rewardsListLiveData.postValue(Resource.error(null))
//            }
//
//            override fun onFetchSuccess(response: GetRewardsListResponse?) {
//             //   viewModelScope.launch { rewardListFlowState.emit(Resource.success(response?.response)) }
//                setUpUiLogic(response?.response)
//            }
//
//            override fun onFetchErrorFromBody(errorBody: String?): String? {
//                return super.onFetchErrorFromBody(getParsingErrorMessage(errorBody))
//            }
//
//        }
    }


    fun getRewardProgress() {
        object : CallDeferedDataLayer<GetRewardProgressResponse?>() {
            override fun fetchData(): Deferred<Response<GetRewardProgressResponse?>> {
                return rewardProgress.invoke()
            }

            override fun onError(messageError: DataLayerError) {
                rewardsListLiveData.postValue(Resource.error(null))
            }

            override fun onFetchSuccess(response: GetRewardProgressResponse?) {
                rewardProgressLiveData.postValue(setUpItem(response?.response))
            }

            override fun onFetchErrorFromBody(errorBody: String?): String? {
                return super.onFetchErrorFromBody(getParsingErrorMessage(errorBody))
            }

        }
    }

    private fun setUpUiLogic(data: List<CourierRewardItem>?) {
        data?.map {
            setUpItem(it)
        }
        data?.let { rewardsListLiveData.postValue(Resource.success(data)) }
    }

    private fun setUpItem(
        courierRewardItem: CourierRewardItem?
    ): CourierRewardItem? {
        courierRewardItem?.apply {
            backGroundColor = getRewardBackground(courierRewardItem)
            rewardTitleText =
                if (courierRewardItem.policyTypeId == RewardTypes.WELCOME.value) R.string.welcome_reward else R.string.daily_reward
            rewardProgressValue = getRewardProgressValue(courierRewardItem)

            rewardFormattedDate =
                rewardsDate?.let { it1 -> DateUtils.extractDateToNewFormatWithoutMilliSecond(it1) }
            if (courierRewardItem.policyTypeId == RewardTypes.WELCOME.value) {
                if (courierRewardItem.status == RewardStatues.IN_PROGRESS.value)
                    showNewRewardPopup = UserSettingPrefs.setNewRewardItem(
                        courierRewardItem,
                        profile.getUserInfo().phoneNumber
                    )
            }
            if (courierRewardItem.status == RewardStatues.ACHIEVED.value)
                showAchievedRewardPopup = UserSettingPrefs.setNewRewardItem(
                    courierRewardItem,
                    profile.getUserInfo().phoneNumber
                )
            statuesText = getRewardStatuesText(courierRewardItem)
            statuesTextColor = checkRewardStatuesColor(courierRewardItem)
        }
        return courierRewardItem
    }

    private fun getRewardBackground(courierRewardItem: CourierRewardItem): Int {
        return if (courierRewardItem.status == RewardStatues.IN_PROGRESS.value) {
            if (courierRewardItem.policyTypeId == RewardTypes.WELCOME.value) R.color.reward_blue
            else R.color.deimed_orange
        } else R.color.deimed_gray
    }

    private fun getRewardProgressValue(courierRewardItem: CourierRewardItem): Int {
        return ((courierRewardItem.achievedOrderCount!!.toDouble() / courierRewardItem.orderCountPerDay!!.toDouble()) * 100).toInt()
    }

    private fun getRewardStatuesText(courierRewardItem: CourierRewardItem): Int {
        return when (courierRewardItem.status) {
            RewardStatues.EXPIRED.value -> R.string.expired
            RewardStatues.ACHIEVED.value -> R.string.achieved
            RewardStatues.TRANSFERRED.value -> R.string.transferred
            else -> R.string.active
        }
    }

    private fun checkRewardStatuesColor(courierRewardItem: CourierRewardItem): Int {
        return when (courierRewardItem.status) {
            RewardStatues.EXPIRED.value -> R.color.red_new
            RewardStatues.ACHIEVED.value -> R.color.green
            else -> R.color.outrageouse_orange
        }
    }
}