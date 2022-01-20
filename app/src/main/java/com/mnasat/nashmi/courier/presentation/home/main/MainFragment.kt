package com.mnasat.nashmi.courier.presentation.home.main

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.viewpager.widget.ViewPager
import com.google.android.gms.maps.model.LatLng
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.MainActivity
import com.mnasat.nashmi.courier.presentation.base.BaseFragment
import com.mnasat.nashmi.courier.presentation.home.runningorders.RunningOrderViewModel
import com.mnasat.nashmi.courier.presentation.utiles.ARG_SPECIFIC_MAIN_TAB
import com.mnasat.nashmi.courier.presentation.utiles.getAppLanguage
import kotlinx.android.synthetic.main.fragment_main.*
import org.koin.androidx.viewmodel.ext.android.sharedViewModel


class MainFragment : BaseFragment() {

    val mainFragmentViewModel by sharedViewModel<MainFragmentViewModel>()
    private val runningOrderViewModel by sharedViewModel<RunningOrderViewModel>()

    var currentLatLng: LatLng? = null
    var currentTabSelection: Int? = -1

    private lateinit var viewPagerAdapter: MainViewPagerAdapter

    companion object {
        var instance: MainFragment? = null
    }


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        instance = this

        return inflater.inflate(R.layout.fragment_main, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initUI()
        initViewPager()

        setSpecificTab()

        listenSocketMethods()

       addObservers()

    }

    private fun listenSocketMethods() {
        mainFragmentViewModel.listenSocketMethods()
    }

    private fun addObservers() {
        runningOrderViewModel.runningOrdersLiveData.observe(viewLifecycleOwner, {
            if (it.data?.isNullOrEmpty() == true)
            {
                if (getAppLanguage() == "en-US") {
                    segmented_control.setSelectedSegment(0)
                } else {
                    segmented_control.setSelectedSegment(2)
                }
            }
            else
                segmented_control.setSelectedSegment(1)
        })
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
       // (activity as MainActivity).showOrHideToolbarButtonsButton(true)
        //(activity as MainActivity).setToolbarTitle(getString(R.string.app_name))
    }

    override fun onResume() {
        super.onResume()
        initUI()
    }

    private fun initViewPager() {

        viewPagerMain.offscreenPageLimit = 3
        segmented_control.setOnSegmentSelectRequestListener {
            if (getAppLanguage() == "en-US") {
                viewPagerMain.currentItem = it.sectionPosition
            } else {
                viewPagerMain.currentItem = 2 - it.sectionPosition
            }
            true
        }

        if (getAppLanguage() == "en-US") {
            segmented_control.setSelectedSegment(0)
        } else {
            segmented_control.setSelectedSegment(2)
        }


        viewPagerAdapter = MainViewPagerAdapter(childFragmentManager, this.requireContext())
        viewPagerMain?.adapter = viewPagerAdapter
        viewPagerMain?.addOnPageChangeListener(object : ViewPager.OnPageChangeListener {

            override fun onPageScrollStateChanged(newPosition: Int) {
            }

            override fun onPageScrolled(
                position: Int,
                positionOffset: Float,
                positionOffsetPixels: Int
            ) {
            }

            override fun onPageSelected(position: Int) {
                if (getAppLanguage() == "en-US") {
                    segmented_control.setSelectedSegment(position)
                } else {
                    segmented_control.setSelectedSegment(2 - position)
                }
            }

        })
    }


}
