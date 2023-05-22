package com.mnasat.nashmi.courier.presentation.assigning

import android.content.Context
import app.shgardi.generalconfig.GeneralConfigSingle
import com.mnasat.nashmi.courier.clean.domain.useCases.base.NashmiApplication
import com.mnasat.nashmi.courier.presentation.authentication.loginandsignup.GetLocaleUserUseCase
import com.shgardi.basecore.pref.ShgardiAuthenticate
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AssigningSingle @Inject constructor(
    @ApplicationContext private val context: Context,
    private val shgardiAuthenticate: ShgardiAuthenticate,
    private val userProfileUseCase: GetLocaleUserUseCase,
    private val forceAssignSocketListener: AssigningListener,
    private val generalConfigSingle: GeneralConfigSingle
) {

    private val orders: MutableList<AssigningOrder> = mutableListOf()

    fun initObservers() {
        observerForegroundStatus()
        observeSocket()
    }

    private fun observeSocket() {
        forceAssignSocketListener.subscribe{
            AssigningLog.e("forceAssignSocketListener",it?.toString())
            val orderId=it?.getOrderId()
            addOrder(orderId)
        }
    }

    fun addOrder(orderId: String?) {
        orderId ?: return

        orders.clear()

        if (hasOrder(orderId)) return
        AssigningSound.play(orderId)
        orders.add(AssigningOrder().apply {
            this.orderId = orderId
            this.counter = AssigningCounter(
                generalConfigSingle.getGeneralConfigModel().getOneToOneTimerAcceptance()
            )
            this.status = AssigningOrderStatus.NOT_DISPLAYED
        })

        launchOrder(orderId)
    }


    private fun observerForegroundStatus() {
        (context.applicationContext as NashmiApplication).inForegroundLD.observeForever {
            if (it == false) return@observeForever

            launchCountingOrder()
        }
    }

    private fun launchCountingOrder() {
        orders.forEach {
            if (it.status == AssigningOrderStatus.NOT_DISPLAYED) it.orderId?.let { it1 ->
                launchOrder(
                    it1
                )
            }
        }
    }

    private fun launchOrder(orderId: String) {
        CoroutineScope(Dispatchers.Default).launch {
            AssigningLog.str("newOrderLD" + " has order=" + hasOrder(orderId))
            if (getOrderStatus(orderId) == AssigningOrderStatus.DISPLAYED) return@launch
            if (getOrderStatus(orderId) == AssigningOrderStatus.TIME_OUT) return@launch
            if (shgardiAuthenticate.isLoggedIn().not()) return@launch
            if (userProfileUseCase.invoke().isSuspended == true) return@launch
            withContext(Dispatchers.Main) {
                (context.applicationContext as NashmiApplication).mCurrentActivity?.let {
                    AssigningActivity.start(it, orderId)
                    updateOrderStatus(orderId, AssigningOrderStatus.DISPLAYED)
                }
            }
        }
    }


    fun getOrder(orderId: String?): AssigningOrder? {
        return orders.firstOrNull { it.orderId == orderId }
    }

    private fun hasOrder(orderId: String?): Boolean {
        return orders.any { it.orderId == orderId }
    }

    private fun updateOrderStatus(orderId: String?, mStatus: AssigningOrderStatus) {
        orders.firstOrNull { it.orderId == orderId }?.apply {
            status = mStatus
        }
    }

    private fun getOrderStatus(orderId: String?): AssigningOrderStatus {
        return orders.firstOrNull { it.orderId == orderId }?.status ?: AssigningOrderStatus.TIME_OUT
    }

    fun rejectOrder(orderId: String?) {
        orders.firstOrNull { it.orderId == orderId }?.apply {
            status = AssigningOrderStatus.TIME_OUT
            counter?.stopCounter()
        }
    }
}