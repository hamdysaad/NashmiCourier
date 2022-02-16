package com.mnasat.nashmi.courier.presentation.assigning

import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.activity.addCallback
import com.mnasat.nashmi.courier.domain.models.responses.GeneralConfig
import com.mnasat.nashmi.courier.gone
import com.mnasat.nashmi.courier.presentation.MainActivity
import com.mnasat.nashmi.courier.presentation.orders.orderacceptence.AcceptOrderFragment
import com.mnasat.nashmi.courier.visible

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

    override fun acceptOrder() {
        AssigningSound.stop(orderId)
        super.acceptOrder()
    }

    override fun dismissOrderView() {
        AssigningSound.stop(orderId)
        super.dismissOrderView()
    }

    private fun back() {
        (activity as MainActivity).navController.popBackStack()
    }

    private fun checkOneToOneAssigning() {
        acceptBinding.back.gone()
        acceptBinding.oneToOneCounter.apply {
            oneToOneCount = GeneralConfig.instance?.oneToOneTimerAcceptance ?: 0
            seekbar.max = oneToOneCount
            seekbar.progress = oneToOneCount
            count.text = oneToOneCount.toString()
            root.visible()

            AssigningSingle.getOrder(orderId)?.counterLD?.observe(
                viewLifecycleOwner
            ) { acceptCount ->
                if (acceptCount == 0) {
                    back()
                    return@observe
                }

                seekbar.progress = acceptCount
                count.text = (acceptCount).toString()

            }
        }
    }

    private fun acceptTime() = GeneralConfig.instance?.oneToOneTimerAcceptance ?: 0


}