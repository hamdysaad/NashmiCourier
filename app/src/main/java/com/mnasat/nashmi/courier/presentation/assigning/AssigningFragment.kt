package com.mnasat.nashmi.courier.presentation.assigning

import android.os.Bundle
import android.view.View
import androidx.activity.addCallback
import app.shgardi.generalconfig.GeneralConfigSingle
import com.mnasat.nashmi.courier.clean.presentation.order_process.NewOrderProcessActivity
import com.mnasat.nashmi.courier.clean.presentation.order_process.OrderProcessLauncher
import com.mnasat.nashmi.courier.domain.usecases.orders.OrdersQueue
import com.mnasat.nashmi.courier.gone
import com.mnasat.nashmi.courier.presentation.orders.orderacceptence.AcceptOrderFragment
import com.mnasat.nashmi.courier.presentation.premiumProgram.single.RunningShiftSingle
import com.mnasat.nashmi.courier.visible
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class AssigningFragment : AcceptOrderFragment() {

    private var oneToOneCount: Int = 0

    @Inject
    lateinit var assigningSingle: AssigningSingle

    @Inject
    lateinit var generalConfigSingle: GeneralConfigSingle

    @Inject
    lateinit var orderProcessLauncher: OrderProcessLauncher

    @Inject lateinit var ordersQueue: OrdersQueue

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
        orderProcessLauncher.from(requireContext())
            .orderId(orderId)
            .start()
    }

    override fun acceptOrder() {
        AssigningSound.stop(orderId)
        super.acceptOrder()
    }

    override fun onOrderDismissed() {
        if (isAdded.not()) return
        AssigningSound.stop(orderId)
        assigningSingle.rejectOrder(orderId)
        runningShiftSingle.refreshActiveShifts()
        activity?.finish()
    }

    override fun dismissOrderView() {
        activity?.finish()
    }

    private fun checkOneToOneAssigning() {
        acceptBinding.back.gone()
        acceptBinding.oneToOneCounter.apply {
            oneToOneCount = generalConfigSingle.getGeneralConfigModel().getOneToOneTimerAcceptance()
            seekbar.max = oneToOneCount
            seekbar.progress = oneToOneCount
            count.text = oneToOneCount.toString()
            root.visible()

            assigningSingle.getOrder(orderId)?.counter?.counterLD?.observe(
                viewLifecycleOwner
            ) { acceptCount ->
                if (acceptCount == 0) {
                    runningShiftSingle.refreshActiveShifts()
                    ordersQueue.refresh()
                    requireActivity().finish()
                    return@observe
                }

                seekbar.progress = acceptCount
                count.text = (acceptCount).toString()

            }
        }
    }

}