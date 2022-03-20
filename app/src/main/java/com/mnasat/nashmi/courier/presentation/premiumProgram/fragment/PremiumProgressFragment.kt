package com.mnasat.nashmi.courier.presentation.premiumProgram.fragment


import android.graphics.Point
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentPremiumProgressBinding
import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseAFragment
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.Name
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.PremiumProgressUiState
import com.mnasat.nashmi.courier.presentation.premiumProgram.vm.PremiumProgramVM
import com.mnasat.nashmi.courier.presentation.utiles.getAppLanguage
import org.koin.androidx.viewmodel.ext.android.viewModel


class PremiumProgressFragment : CourierAppBaseAFragment<FragmentPremiumProgressBinding>() {
    private val vm: PremiumProgramVM by viewModel()
    private var premiumProgress: PremiumProgressUiState? = null
    var premiumProgramContainerVisibility = true
    override val layoutRes: Int
        get() = R.layout.fragment_premium_progress

    override fun initUI(savedInstanceState: Bundle?) {
        bindingUI()
        addObserver()
    }

    private fun bindingUI() {
//        val premiumProgress = PremiumProgressUiState()
        binding.premiumProgress = premiumProgress
        binding.viewModel = vm
        binding.lifecycleOwner = this

//        val city = Name("Sharkia", "Sharkia")
//        val zone = Name("Sharkia", "Sharkia")
//        premiumProgress.city = city
//        premiumProgress.zone = zone
//
//        setPositionProgressValue(premiumProgress.calcPercentage())
////        if (vm.isFirstShowTimer.value == true) {
//        vm.calcShiftProgressTimer(
//            premiumProgress.getTimeFromHourInt()!!,
//            premiumProgress.getTimeToHourInt()!!
//        )
//        vm.isFirstShowTimer.value = false
////        }
    }

    private fun addObserver() {
        showDialogLoading()
        vm.getRunningShift {
            hideDialogLoading()
            binding.premiumProgress = it
            setPositionProgressValue(it?.calcPercentage())
            if (vm.isFirstShowTimer.value == true) {
                vm.calcShiftProgressTimer(it?.getTimeFromHourInt()!!, it.getTimeToHourInt())
                vm.isFirstShowTimer.value = false
            }
        }
    }

    private fun setPositionProgressValue(progress: Int?) {
        val maxSizePoint = Point()
        requireActivity().windowManager.defaultDisplay.getSize(maxSizePoint)
        val maxX = maxSizePoint.x
        Handler(Looper.getMainLooper()).post {
            val position: Int =
                (progress?.times((binding.premiumProgressbar.width - 2))
                    ?: 0) / binding.premiumProgressbar.max
            val textViewX: Int = position - binding.tvPercentage.width / 2
            var finalX =
                if (binding.tvPercentage.width + textViewX > maxX) maxX - binding.tvPercentage.width else textViewX - binding.tvPercentage.width
            if (getAppLanguage() == "ar" || getAppLanguage() == "ar-SA") {
                if (binding.tvPercentage.width + textViewX > maxX) maxX - binding.tvPercentage.width else textViewX + binding.tvPercentage.width
                finalX = -finalX
            }
            binding.tvPercentage.translationX = finalX.toFloat()
        }
    }

}