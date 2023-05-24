//package com.mnasat.nashmi.courier.presentation.odrd.custom
//
//import android.graphics.Color
//import androidx.core.content.ContextCompat
//import com.google.android.libraries.navigation.StylingOptions
//import com.google.android.libraries.navigation.SupportNavigationFragment
//import com.mnasat.nashmi.courier.R
//
//class ShgardiNavigationFragment : SupportNavigationFragment() {
//
//    override fun onStart() {
//        super.onStart()
//        val options = StylingOptions().apply {
//            headerDistanceValueTextColor(getHeaderTextColor())
//            headerDistanceUnitsTextColor(getHeaderTextColor())
//            headerInstructionsTextColor(getHeaderTextColor())
//            headerLargeManeuverIconColor(getHeaderTextColor())
//            headerGuidanceRecommendedLaneColor(getHeaderTextColor())
//            setForceNightMode(1)
//
//
//            //then
//            headerSmallManeuverIconColor(getNextStepColor())
//            headerNextStepTextColor(getNextStepColor())
//
//            //header background
//            primaryDayModeThemeColor(getHeaderBGColor())
//        }
//
//        setStylingOptions(options)
//    }
//
//    private fun getHeaderTextColor() = ContextCompat.getColor(
//        requireContext(),
//        R.color.taupe
//    )
//
//    private fun getHeaderBGColor() = ContextCompat.getColor(
//        requireContext(),
//        R.color.grain_yellow
//    )
//
//    private fun getNextStepColor() = ContextCompat.getColor(
//        requireContext(),
//        R.color.white
//    )
//
//}