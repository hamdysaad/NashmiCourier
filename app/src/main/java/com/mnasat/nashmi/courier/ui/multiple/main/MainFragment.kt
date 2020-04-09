package com.mnasat.nashmi.courier.ui.multiple.main

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.viewpager.widget.ViewPager
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.ui.fragment.BaseFragment
import com.mnasat.nashmi.courier.utilis.ARG_SPECIFIC_MAIN_TAB
import kotlinx.android.synthetic.main.fragment_main.*


class MainFragment : BaseFragment() {

    companion object {
        var instance: MainFragment? = null
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {

        instance = this
        return inflater.inflate(R.layout.fragment_main, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        initViewPager()

        setSpecificTab()
    }

    private fun setSpecificTab() {
        if (arguments == null)
            return

        arguments.let {
            val desiredTab = it?.getInt(ARG_SPECIFIC_MAIN_TAB)
            viewPagerMain.currentItem = desiredTab!!
        }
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
        tabMain.addTab(tabMain.newTab().setText(R.string.orders_panel))
        tabMain.addTab(tabMain.newTab().setText(R.string.running_order))
        tabMain.addTab(tabMain.newTab().setText(R.string.map))
        tabMain.tabGravity = com.google.android.material.tabs.TabLayout.GRAVITY_FILL
        val viewPagerAdapter = MainViewPagerAdapter(childFragmentManager, this.context!!)
        viewPagerMain!!.adapter = viewPagerAdapter
        viewPagerMain.addOnPageChangeListener(com.google.android.material.tabs.TabLayout.TabLayoutOnPageChangeListener(tabMain))
        tabMain.setupWithViewPager(viewPagerMain)
        viewPagerMain.offscreenPageLimit = 1
        viewPagerMain?.addOnPageChangeListener(object : ViewPager.OnPageChangeListener {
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
