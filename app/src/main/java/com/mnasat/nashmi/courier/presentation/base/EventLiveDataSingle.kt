package com.mnasat.nashmi.courier.presentation.base

import android.content.Context
import android.content.Intent
import com.mnasat.nashmi.courier.clean.domain.useCases.base.NashmiApplication
import com.mnasat.nashmi.courier.clean.presentation.order_process.NewOrderProcessActivity
import com.mnasat.nashmi.courier.presentation.dialog.confirm.ConfirmOrderPaidDialog
import com.mnasat.nashmi.courier.presentation.utiles.orderId
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EventLiveDataSingle @Inject constructor(
    @ApplicationContext private val context: Context
) {

    var isForeGround = false

    private val userPaidTheOrderListener: (String) -> Unit = { orderId->
        if (isForeGround) {
            CoroutineScope(Dispatchers.Main).launch {
                (context as NashmiApplication).mCurrentActivity?.let {
                    ConfirmOrderPaidDialog(it).showDialog()
                }
            }
            context.sendBroadcast(Intent(NewOrderProcessActivity.WHEN_USER_PAY_ORDER).apply {
                putExtra(NewOrderProcessActivity.ORDER_ID,orderId)
            })
        }
    }


    fun setOnUserPaidOrder(orderId: String?) {
        userPaidTheOrderListener.invoke(orderId ?: return)
    }

    init {
        registerObservers()
    }

    //on foreground state
    fun registerObservers() {
        Timber.i("App Entered Foreground")
        isForeGround = true
    }

    //on background state
    fun unRegisterObservers() {
        Timber.i("App Entered Background")
        isForeGround = false
    }

}