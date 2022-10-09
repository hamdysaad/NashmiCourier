package com.mnasat.nashmi.courier.presentation.finance.loyalty.points_history

import android.os.Bundle
import androidx.navigation.fragment.navArgs
import com.google.android.material.tabs.TabLayoutMediator
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentPointsHistoryBinding
import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseAFragment
import com.mnasat.nashmi.courier.presentation.finance.loyalty.points_history.adapters.ViewPagerStateAdapter

class PointsHistoryFragment :
    CourierAppBaseAFragment<FragmentPointsHistoryBinding>() {
    private val args: PointsHistoryFragmentArgs by navArgs()

    private fun setUpViews() {
        updateAvailablePoints()
        binding.pager.isUserInputEnabled = false
        binding.pager.let { viewPager2 ->
            val viewPagerStateAdapter = ViewPagerStateAdapter(this)
            viewPagerStateAdapter.addItem(AvailablePointsFragment())
            viewPagerStateAdapter.addItem(UsedPointsFragment())
            viewPagerStateAdapter.addItem(ExpiredPointsFragment())
            viewPager2.adapter = viewPagerStateAdapter
            TabLayoutMediator(binding.tabLayoutPoints, binding.pager) { tab, position ->
                when (position) {
                    0 -> tab.text = getString(R.string.earned_points)
                    1 -> tab.text = getString(R.string.used_points)
                    else -> tab.text = getString(R.string.expired_points)
                }

            }.attach()
        }
    }

    private fun updateAvailablePoints() {
        binding.tvMyPoints.text = args.pointsCount.plus(" ${getString(R.string.points)}")
    }

    override val layoutRes: Int
        get() = R.layout.fragment_points_history

    override fun initUI(savedInstanceState: Bundle?) {
        setUpViews()
    }


}