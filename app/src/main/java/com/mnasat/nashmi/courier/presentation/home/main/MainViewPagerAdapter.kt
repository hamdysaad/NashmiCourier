package com.mnasat.nashmi.courier.presentation.home.main

import android.content.Context
import androidx.fragment.app.*
import androidx.fragment.app.FragmentStatePagerAdapter.BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT
import androidx.lifecycle.Lifecycle
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.base.NashmiApplication.Companion.context
import com.mnasat.nashmi.courier.presentation.home.map.HeatMapFragment
import com.mnasat.nashmi.courier.presentation.home.orderpanel.OrderPanelFragment
import com.mnasat.nashmi.courier.presentation.home.runningorders.RunningOrdersFragment


class MainViewPagerAdapter(fm: FragmentManager,lifecycle: Lifecycle):
    FragmentStateAdapter(fm , lifecycle){

//    private val fragmentList = ArrayList<Fragment>()
//    private val fragmentTitleList = ArrayList<String>()



//    override fun getPageTitle(position: Int): CharSequence? {
//        return fragmentTitleList[position]
////            0 -> context.getString(R.string.orders_panel)
////            1 -> context.getString(R.string.running_order)
////            2 -> context.getString(R.string.map)
////            else -> null
//
//    }

//    fun addFragment(fragment: Fragment, title:String){
//        fragmentList.add(fragment)
//        fragmentTitleList.add(title)
//    }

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