package com.mnasat.nashmi.courier.revamp.home.main

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.lifecycle.Observer
import androidx.viewpager.widget.ViewPager
import com.google.android.gms.maps.model.LatLng
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.model.drivier_status.ChangeDriverStatusModel
import com.mnasat.nashmi.courier.revamp.order.order_process.OrderProcessViewModel
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.ui.activity.base.BaseFragment
import com.mnasat.nashmi.courier.ui.multiple.bean.HomeTabs
import com.mnasat.nashmi.courier.ui.multiple.other.MainViewPagerAdapter
import com.mnasat.nashmi.courier.ui.multiple.runningOrders.RunningOrderVM
import com.mnasat.nashmi.courier.utilis.*
import kotlinx.android.synthetic.main.fragment_main.*
import org.koin.androidx.viewmodel.ext.android.sharedViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel


class MainFragment : BaseFragment() {

    val model by sharedViewModel<MainFragmentViewModel>()

    val orderProcessViewModel by viewModel<OrderProcessViewModel>()

    var currentLatLng: LatLng? = null
    lateinit var viewPagerAdapter: MainViewPagerAdapter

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

        initUI()

        initViewPager()

        setSpecificTab()

        listenSocketMethods()

        addObservers()

    }

    private fun listenSocketMethods() {
        model.listenSocketMethods()
    }

    private fun getCurrentLocation() {
        FusedLocationUtils(requireActivity()).requestLocationUpdates()?.observe(this, Observer {

//            Toast.makeText(context , "MainFragment updateLocation ${it.toString()}" , Toast.LENGTH_LONG).show() // Todo will be removed


            // todo change latlng for testing
//            currentLatLng = LatLng(it.latitude, it.longitude)
            currentLatLng = LatLng(29.965050619011372,31.248923242092129)
            model.getOrderQueue(29.965050619011372, 31.248923242092129)
            sendCurrentLocation(currentLatLng)
        })
    }


    private fun addObservers() {

        model.orderReceivedLiveData.observe(viewLifecycleOwner, Observer {
            if (viewPagerMain?.currentItem == HomeTabs.RUNNING_ORDER)
                viewPagerMain?.currentItem = HomeTabs.ORDER_PANEL
        })
    }

    private fun sendCurrentLocation(latLng: LatLng?) {
        orderProcessViewModel.sendUpdateLocation(latLng)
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
        (activity as MainActivity).setToolbarTitle(getString(R.string.app_name))
    }

    override fun onResume() {
        super.onResume()
        initUI()
        getCurrentLocation()
    }

    private fun initViewPager() {

        model.selectedTab.observe(viewLifecycleOwner, Observer {
            segmented_control.setSelectedSegment(it)
        })

        viewPagerMain.offscreenPageLimit = 3

        if (getAppLanguage() == "en-US") {
           model.setSelectedTab(0)
        } else {
            model.setSelectedTab(2)
        }
        segmented_control.setOnSegmentSelectRequestListener {
            if (getAppLanguage() == "en-US") {
                viewPagerMain.currentItem = it.sectionPosition
            } else {
                viewPagerMain.currentItem = 2 - it.sectionPosition

            }
            true
        }

        viewPagerAdapter = MainViewPagerAdapter(childFragmentManager, this.requireContext())
        viewPagerMain?.adapter = viewPagerAdapter
        viewPagerMain?.addOnPageChangeListener(object : ViewPager.OnPageChangeListener {
            var currentPosition = 0

            override fun onPageScrollStateChanged(newPosition: Int) {

            }

            override fun onPageScrolled(position: Int, positionOffset: Float, positionOffsetPixels: Int) {
            }

            override fun onPageSelected(position: Int) {
//                (viewPagerAdapter.getItem(position) as FragmentLifecycle).onResumeFragment()
//                (viewPagerAdapter.getItem(currentPosition) as FragmentLifecycle).onPauseFragment()


                if (getAppLanguage() == "en-US") {
                    model.setSelectedTab(position)
//                    segmented_control.setSelectedSegment(currentPosition)
                } else {
                    model.setSelectedTab(2 - position)
//                    segmented_control.setSelectedSegment(2 - currentPosition)
                }

            }

        })
    }

}
