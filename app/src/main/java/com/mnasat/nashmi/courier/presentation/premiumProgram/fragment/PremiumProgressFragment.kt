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
import com.mnasat.nashmi.courier.presentation.utiles.getAppLanguage


class PremiumProgressFragment : CourierAppBaseAFragment<FragmentPremiumProgressBinding>() {
    override val layoutRes: Int
        get() = R.layout.fragment_premium_progress

    override fun initUI(savedInstanceState: Bundle?) {
        bindingUI()
    }

    private fun bindingUI() {
        val premiumProgress = PremiumProgressUiState()
        val city = Name("Sharkia, Dammam")
        premiumProgress.city = city
        binding.premiumProgress = premiumProgress
        setPositionProgressValue(premiumProgress.getPercentage())
    }


    private fun setPositionProgressValue(progress: Int) {
        val maxSizePoint = Point()
        requireActivity().windowManager.defaultDisplay.getSize(maxSizePoint)
        val maxX = maxSizePoint.x
        Handler(Looper.getMainLooper()).post {
            val position: Int =
                progress * (binding.premiumProgressbar.width - 2) / binding.premiumProgressbar.max
            val textViewX: Int = position - binding.tvPercentage.width / 2
            var finalX =
                if (binding.tvPercentage.width + textViewX > maxX) maxX - binding.tvPercentage.width else textViewX
            if (getAppLanguage() == "ar" || getAppLanguage() == "ar-SA") {
                finalX = -finalX
            }
            binding.tvPercentage.translationX = finalX.toFloat()
        }
    }

}