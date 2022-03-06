package com.mnasat.nashmi.courier.data.datasource.localprefrences

import com.mnasat.nashmi.courier.data.remote.ApiServices
import org.koin.core.KoinComponent

class FinanceLocalPreferencesDataSource() {


  suspend fun isRewardPopupOpened (rewardId:String) = true

}