package com.mnasat.nashmi.courier.domain.claim_money

import app.shgardi.generalconfig.GeneralConfig
import app.shgardi.generalconfig.GeneralConfigSingle
import base.coreresource.BaseStrings
import base.shgardi.basestructure.utils.ToastUtils
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.domain.usecases.orders.RunningOrders
import com.shgardi.basecore.App
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import shgardi.finance.wallet.domain.ClaimMoneyRequestInterface
import timber.log.Timber

class ClaimMoneyRequestImpl(
    private val app: App,
    private val runningOrders: RunningOrders,
    private val generalConfig: GeneralConfigSingle
): ClaimMoneyRequestInterface {

    override suspend fun canWithdraw(): Boolean {
        val isHasRunningOrders =  runningOrders.getRunningOrders().data?.isNotEmpty() ?: false
        val orderRunningWithdrawal = generalConfig.getGeneralConfigModel().isOrderRunningWithdrawal()
        Timber.e("canWithdraw isHasRunningOrders : $isHasRunningOrders, orderRunningWithdrawal : $orderRunningWithdrawal")
      return orderRunningWithdrawal || !isHasRunningOrders
    }

    override fun showCantWithdraw() {
        val context  = app.applicationContext
        ToastUtils.showErrorToast(context , context.getString(BaseStrings.cant_withdraw) )
    }

}


@Module
@InstallIn(SingletonComponent::class)
object ClaimMoneyRequestInterfaceModule{

    @Provides
    fun provideClaimMoneyRequestInterface( app: App, generalConfig: GeneralConfigSingle, runningOrders: RunningOrders):
            ClaimMoneyRequestInterface = ClaimMoneyRequestImpl(app, runningOrders, generalConfig)


}