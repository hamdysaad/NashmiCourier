package com.mnasat.nashmi.courier.ui.multiple.main

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.viewpager.widget.ViewPager
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.ui.fragment.BaseFragment
import kotlinx.android.synthetic.main.fragment_main.*


class MainFragment : BaseFragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {

        return inflater.inflate(R.layout.fragment_main, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        initViewPager()
    }

    private fun initUI() {
        (activity as MainActivity).showOrHideToolbarButtonsButton(true)
        (activity as MainActivity).setMarginBetweenToolbarAndFrag()
        (activity as MainActivity).setToolbarTitle(getString(R.string.app_name))

    }

    override fun onResume() {
        super.onResume()
        initUI()
    }

    private fun initViewPager() {
        tab_layout_main.addTab(tab_layout_main.newTab().setText(R.string.orders_panel))
        tab_layout_main.addTab(tab_layout_main.newTab().setText(R.string.running_order))
        tab_layout_main.addTab(tab_layout_main.newTab().setText(R.string.map))
        tab_layout_main.tabGravity = com.google.android.material.tabs.TabLayout.GRAVITY_FILL
        val viewPagerAdapter = MainViewPagerAdapter(childFragmentManager, this.context!!)
        viewpager_main_container!!.adapter = viewPagerAdapter
        viewpager_main_container.addOnPageChangeListener(com.google.android.material.tabs.TabLayout.TabLayoutOnPageChangeListener(tab_layout_main))
        tab_layout_main.setupWithViewPager(viewpager_main_container)
        viewpager_main_container.offscreenPageLimit = 1
        viewpager_main_container?.addOnPageChangeListener(object : ViewPager.OnPageChangeListener {
            var currentPosition = 0

            override fun onPageScrollStateChanged(newPosition: Int) {

            }

            override fun onPageScrolled(position: Int, positionOffset: Float, positionOffsetPixels: Int) {
            }

            override fun onPageSelected(position: Int) {
                (viewPagerAdapter.getItem(position) as FragmentLifecycle).onResumeFragment()
                (viewPagerAdapter.getItem(currentPosition) as FragmentLifecycle).onPauseFragment()
                currentPosition = position
            }

        })
    }
}
