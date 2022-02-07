package com.mnasat.nashmi.courier.presentation.reward

import androidx.lifecycle.MutableLiveData
import base.shgardi.basestructure.base.authentication.ProfilePref
import base.shgardi.basestructure.data_layer.DataLayerError
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.remote.deferred.CallDeferedDataLayer
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.data.local.prefrences.UserSettingPrefs
import com.mnasat.nashmi.courier.domain.models.responses.CourierRewardItem
import com.mnasat.nashmi.courier.domain.models.responses.GetRewardProgressResponse
import com.mnasat.nashmi.courier.domain.models.responses.GetRewardsListResponse
import com.mnasat.nashmi.courier.domain.usecases.rewards.GetCourierRewardProgress
import com.mnasat.nashmi.courier.domain.usecases.rewards.GetCourierRewards
import com.mnasat.nashmi.courier.presentation.base.BaseViewModel
import com.mnasat.nashmi.courier.presentation.utiles.DateUtils
import com.mnasat.nashmi.courier.presentation.utiles.DateUtils.convertDateToHour
import com.mnasat.nashmi.courier.presentation.utiles.DateUtils.convertDateToHourWithoutMilliSecond
import com.mnasat.nashmi.courier.presentation.utiles.DateUtils.toTimeOnly
import kotlinx.coroutines.Deferred
import retrofit2.Response

class RewardViewModel(
    val rewardsUseCase: GetCourierRewards,
    val rewardProgress: GetCourierRewardProgress
) : BaseViewModel() {


    val rewardsListLiveData = MutableLiveData<Resource<List<CourierRewardItem>>>()
    val rewardProgressLiveData = MutableLiveData<CourierRewardItem>()


    fun getRewardsList() {
        rewardsListLiveData.postValue(Resource.loading(null))
        object : CallDeferedDataLayer<GetRewardsListResponse?>() {
            override fun fetchData(): Deferred<Response<GetRewardsListResponse?>> {
                return rewardsUseCase.invoke()
            }

            override fun onError(messageError: DataLayerError?) {
                rewardsListLiveData.postValue(Resource.error(null))
            }

            override fun onFetchSuccess(response: GetRewardsListResponse?) {
//                if (response?.response?.isEmpty() == true)
//                    setUpUiLogic(getFakeList())
//                else
                            setUpUiLogic(response?.response)
            }

            override fun onFetchErrorFromBody(errorBody: String?): String? {
                return super.onFetchErrorFromBody(getParsingErrorMessage(errorBody))
            }

        }
    }


    fun getRewardProgress() {
        object : CallDeferedDataLayer<GetRewardProgressResponse?>() {
            override fun fetchData(): Deferred<Response<GetRewardProgressResponse?>> {
                return rewardProgress.invoke()
            }

            override fun onError(messageError: DataLayerError?) {
                rewardsListLiveData.postValue(Resource.error(null))
            }

            override fun onFetchSuccess(response: GetRewardProgressResponse?) {
//                if (response?.response == null)
//                  rewardProgressLiveData.postValue(setUpItem(getFakeList()[0]))
//                else
                  rewardProgressLiveData.postValue(setUpItem(response?.response))
            }

            override fun onFetchErrorFromBody(errorBody: String?): String? {
                return super.onFetchErrorFromBody(getParsingErrorMessage(errorBody))
            }

        }
    }

    fun getFakeList(): List<CourierRewardItem> {
        return listOf(
            CourierRewardItem(
                "3fa85f64-5717-4562-b3fc-2c963f66afa6",
                "2022-01-31T12:08:35.852Z",
                20f,
                5,
                3,
                1,
                1
            ),
            CourierRewardItem(
                "3fa85f64-5717-4562-b3fc-2c963f66afa4",
                "2022-02-05T12:10:35.852Z",
                10f,
                5,
                2,
                2,
                1
            ),
            CourierRewardItem(
                "3fa85f64-5717-4562-b3fc-2c963f66afa7",
                "2022-02-06T12:06:35.852Z",
                50f,
                5,
                1,
                3,
                2
            ),
            CourierRewardItem(
                "3fa85f64-5717-4562-b3fc-2c963f66afa7",
                "2022-02-06T12:06:35.852Z",
                50f,
                5,
                5,
                3,
                3
            ),
            CourierRewardItem(
                "3fa85f64-5717-4562-b3fc-2c963f66afa7",
                "2022-02-06T12:06:35.852Z",
                20f,
                5,
                5,
                3,
                4
            )
        )
    }

    private fun setUpUiLogic(data: List<CourierRewardItem>?) {
        data?.map {
            setUpItem(it)
        }
        data?.let { rewardsListLiveData.postValue(Resource.success(data)) }
    }

    private fun setUpItem(courierRewardItem: CourierRewardItem?): CourierRewardItem? {
        courierRewardItem?.apply {
            backGroundColor = getRewardBackground(courierRewardItem)
            rewardTitleText =
                if (courierRewardItem.policyTypeId == RewardTypes.WELCOME.value) R.string.welcome_reward else R.string.daily_reward
            rewardProgressValue = getRewardProgressValue(courierRewardItem)
            rewardsTime =
                courierRewardItem.rewardsDate?.let { convertDateToHourWithoutMilliSecond(it) }
            rewardsDate =
                rewardsDate?.let { it1 -> DateUtils.extractDateToNewFormatWithoutMilliSecond(it1) }
            showTranslatedRewardPopup =  (courierRewardItem.status == RewardStatues.ACHIEVED.value && !UserSettingPrefs.setNewRewardItem(courierRewardItem.id))
              showAchievedRewardPopup =  (courierRewardItem.status == RewardStatues.TRANSFERRED.value && !UserSettingPrefs.setNewRewardItem(courierRewardItem.id))
            showNewRewardPopup =  (courierRewardItem.status == RewardStatues.IN_PROGRESS.value && !UserSettingPrefs.setNewRewardItem(courierRewardItem.id))
           statuesText = getRewardStatuesText(courierRewardItem)
            statuesTextColor = checkRewardStatuesColor(courierRewardItem)
        }
        return courierRewardItem
    }

    private fun getRewardBackground(courierRewardItem: CourierRewardItem): Int? {
        return if (courierRewardItem.status == RewardStatues.IN_PROGRESS.value) {
            if (courierRewardItem.policyTypeId == RewardTypes.WELCOME.value) R.color.deimed_orange
            else R.color.reward_blue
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
            RewardStatues.ACHIEVED.value -> R.color.yellow_orange
            else -> R.color.green
        }
    }
}