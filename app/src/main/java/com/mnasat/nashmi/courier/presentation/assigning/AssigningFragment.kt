package com.mnasat.nashmi.courier.presentation.assigning

import android.os.Bundle
import android.view.View
import androidx.activity.addCallback
import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.base.signalr.CourierSignalRService
import com.mnasat.nashmi.courier.base.signalr.enums.SocketMethodListener
import com.mnasat.nashmi.courier.clean.presentation.order_process.NewOrderProcessActivity
import com.mnasat.nashmi.courier.domain.models.responses.GeneralConfig
import com.mnasat.nashmi.courier.gone
import com.mnasat.nashmi.courier.presentation.orders.orderacceptence.AcceptOrderFragment
import com.mnasat.nashmi.courier.presentation.premiumProgram.single.RunningShiftSingle
import com.mnasat.nashmi.courier.presentation.utiles.DRIVER_CANCEL_ORDER
import com.mnasat.nashmi.courier.visible
import org.koin.android.ext.android.inject
import org.koin.core.inject

class AssigningFragment : AcceptOrderFragment() {

    private var oneToOneCount: Int = 0

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        checkOneToOneAssigning()

        handleBack()
    }

    private fun handleBack() {
        requireActivity().onBackPressedDispatcher.addCallback(this, onBackPressed = {

        })
    }

    override fun navigateToOrderProcess(orderId: String?) {
        super.navigateToOrderProcess(orderId)
        requireActivity().finish()
        NewOrderProcessActivity.start(requireContext(), orderId)
    }

    override fun acceptOrder() {
        AssigningSound.stop(orderId)
        super.acceptOrder()
    }

    override fun onOrderDismissed() {
        AssigningSound.stop(orderId)
        AssigningSingle.rejectOrder(orderId)
        AssigningLog.str("order dismissed")
        RunningShiftSingle.refreshActiveShifts()
        requireActivity().finish()
    }

    private fun checkOneToOneAssigning() {
        acceptBinding.back.gone()
        acceptBinding.oneToOneCounter.apply {
            oneToOneCount = GeneralConfig.instance?.oneToOneTimerAcceptance ?: 0
            seekbar.max = oneToOneCount
            seekbar.progress = oneToOneCount
            count.text = oneToOneCount.toString()
            root.visible()

            AssigningSingle.getOrder(orderId)?.counter?.counterLD?.observe(
                viewLifecycleOwner
            ) { acceptCount ->
                if (acceptCount == 0) {
                    RunningShiftSingle.getActiveShifts(3)
                    requireActivity().finish()
                    return@observe
                }

                seekbar.progress = acceptCount
                count.text = (acceptCount).toString()

            }
        }
    }

}