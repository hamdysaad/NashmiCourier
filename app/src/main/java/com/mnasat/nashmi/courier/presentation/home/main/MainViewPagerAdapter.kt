package com.mnasat.nashmi.courier.presentation.home.main

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.Lifecycle
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.mnasat.nashmi.courier.presentation.home.map.HeatMapFragment
import com.mnasat.nashmi.courier.presentation.home.orderpanel.OrderPanelFragment
import com.mnasat.nashmi.courier.presentation.home.runningorders.RunningOrdersFragment


class MainViewPagerAdapter(fm: FragmentManager,lifecycle: Lifecycle):
    FragmentStateAdapter(fm , lifecycle){

    companion object {
        internal const val NUM_FRAGMENTS = 3
    }

    override fun getItemCount(): Int {
        return NUM_FRAGMENTS
    }

    override fun createFragment(position: Int): Fragment {
        return when(position){
            0 -> OrderPanelFragment()
            1 -> RunningOrdersFragment()
            2 -> HeatMapFragment()
        else -> OrderPanelFragment()
        }

    }
}