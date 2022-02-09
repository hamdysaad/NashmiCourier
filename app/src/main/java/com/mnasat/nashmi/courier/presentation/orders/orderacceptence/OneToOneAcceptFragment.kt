package com.mnasat.nashmi.courier.presentation.orders.orderacceptence

import android.os.Bundle
import android.view.View
import androidx.activity.addCallback
import androidx.lifecycle.lifecycleScope
import com.mnasat.nashmi.courier.domain.models.responses.GeneralConfig
import com.mnasat.nashmi.courier.gone
import com.mnasat.nashmi.courier.presentation.MainActivity
import com.mnasat.nashmi.courier.visible
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class OneToOneAcceptFragment : AcceptOrderFragment() {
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

    private fun back() {
        (activity as MainActivity).navController.popBackStack()
    }

    private fun checkOneToOneAssigning() {
        acceptBinding.back.gone()
        acceptBinding.oneToOneCounter.apply {
            oneToOneCount = GeneralConfig.instance?.oneToOneTimerAcceptance ?: 0
            seekbar.max = oneToOneCount
            count.text = oneToOneCount.toString()
            root.visible()

            lifecycleScope.launch {
                for (i in 0..oneToOneCount) {
                    if (oneToOneCount == 0) {
                        back()
                        return@launch
                    }

                    seekbar.progress = i
                    oneToOneCount--
                    count.text = oneToOneCount.toString()
                    delay(1000)
                }
            }

        }
    }

}