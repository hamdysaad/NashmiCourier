package com.mnasat.nashmi.courier.ui.multiple.other

import android.content.Context
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentPagerAdapter
import androidx.fragment.app.FragmentStatePagerAdapter
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.ui.fragment.home.HomeFragment
import com.mnasat.nashmi.courier.ui.multiple.orderPanel.OrderPanelFragment
import com.mnasat.nashmi.courier.ui.multiple.runningOrders.RunningOrdersFragment


class MainViewPagerAdapter(fm: androidx.fragment.app.FragmentManager, private val context: Context) : FragmentStatePagerAdapter(fm, BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT) {
    private var orderPanel = OrderPanelFragment()
    private var runningOrder = RunningOrdersFragment()
    private var map = HomeFragment()


    override fun getItem(position: Int): Fragment {
        return when (position) {
            0 -> orderPanel
            1 -> runningOrder
            2 -> map
            else -> orderPanel
        }
    }

    override fun getCount(): Int {
        return NUM_FRAGMENTS
    }
    
    override fun destroyItem(container: ViewGroup, position: Int, `object`: Any) {
        super.destroyItem(container, position, `object`)
    }

    override fun getPageTitle(position: Int): CharSequence? {
        return when (position) {
            0 -> context.getString(R.string.orders_panel)
            1 -> context.getString(R.string.running_order)
            2 -> context.getString(R.string.map)
            else -> null
        }
    }

    companion object {
        internal const val NUM_FRAGMENTS = 3
    }
}