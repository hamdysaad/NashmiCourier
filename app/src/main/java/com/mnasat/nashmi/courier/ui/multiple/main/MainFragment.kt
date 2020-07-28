package com.mnasat.nashmi.courier.ui.multiple.main

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.viewpager.widget.ViewPager
import com.appizona.yehiahd.fastsave.FastSave
import com.google.android.gms.maps.model.LatLng
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.model.drivier_status.ChangeDriverStatusModel
import com.mnasat.nashmi.courier.model.send_driver_location.Location
import com.mnasat.nashmi.courier.model.send_driver_location.SendDriverLocationModel
import com.mnasat.nashmi.courier.service.signalr.SignalRService
import com.mnasat.nashmi.courier.socket.UPDATE_DRIVER_LOCATION
import com.mnasat.nashmi.courier.ui.SocketViewModel
import com.mnasat.nashmi.courier.ui.activity.base.BaseFragment
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.ui.multiple.bean.HomeTabs
import com.mnasat.nashmi.courier.ui.multiple.other.FragmentLifecycle
import com.mnasat.nashmi.courier.ui.multiple.other.MainViewPagerAdapter
import com.mnasat.nashmi.courier.utilis.*
import kotlinx.android.synthetic.main.fragment_main.*


class MainFragment : BaseFragment() {

    val model by viewModels<MainFragmentViewModel>()
    val socketViewModel by activityViewModels<SocketViewModel>()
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

        addListeners()

        addObservers()

    }

    private fun listenSocketMethods() {
        socketViewModel.listenSocketMethods()
    }

    private fun getCurrentLocation() {
        FusedLocationUtils(activity!!).requestLocationUpdates()?.observe(this, Observer {
            MainActivity.instance?.currentLatLng = LatLng(it.latitude, it.longitude)
            model.getOrderQueue(it.latitude, it.longitude)
            sendCurrentLocation()
        })
    }


    private fun addObservers() {
        model.changeDriverStatusLiveData.observe(this, Observer {
            if (it.response == null)
                return@Observer

            MainActivity.instance!!.isConnected = it.response.isOnline
            VibrationUtils.playVibrationTick(context!!, 75)
            MainActivity.instance?.statusLiveDate?.postValue(it.response.isOnline)

        })

        socketViewModel.orderReceivedLiveData.observe(this, Observer {
            if (viewPagerMain?.currentItem == HomeTabs.RUNNING_ORDER)
                viewPagerMain?.currentItem = HomeTabs.ORDER_PANEL
        })

        model.getRunningOrders()
        model.runningOrdersLiveData.observe(viewLifecycleOwner, Observer { it ->
            MainActivity.instance?.hasOrder = it.response.isNotEmpty()

        })


    }

    private fun sendCurrentLocation() {
        SignalRService.instance?.sendMessage(UPDATE_DRIVER_LOCATION,
                SendDriverLocationModel().apply {
                    location = Location().apply {
                        latitude = MainActivity.instance?.currentLatLng?.latitude
                        longitude = MainActivity.instance?.currentLatLng?.longitude
                    }
                    orderId = FastSave.getInstance().getString(ORDER_ID, "")
                })
    }

    private fun addListeners() {
        toggleSwitch?.setOnToggledListener { _, isOn ->
            if (!checkInternet(context!!)) {
                return@setOnToggledListener
            }

            if (!isOn && MainActivity?.instance?.hasOrder!!) {
                doToast(requireContext(), getString(R.string.you_have_running_order))
                Handler(Looper.getMainLooper()).postDelayed({ toggleSwitch?.isOn = true }, 400)
                if (MainActivity.instance?.currentLatLng == null) {
                    doToast(context!!, getString(R.string.open_gps))
                    return@setOnToggledListener
                }


            } else {
                model.changeDriverStatus(ChangeDriverStatusModel().apply {
                    isOnline = isOn
                    latitude = MainActivity.instance?.currentLatLng?.latitude
                    longitude = MainActivity.instance?.currentLatLng?.longitude
                })
            }

        }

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
        MainActivity.instance?.statusLiveDate?.observe(viewLifecycleOwner, Observer { isOnline ->
            toggleSwitch?.isOn = isOnline
            if (isOnline)
                model.getOrderQueue(MainActivity.instance?.currentLatLng?.latitude, MainActivity.instance?.currentLatLng?.longitude)

        })
    }

    override fun onResume() {
        super.onResume()
        initUI()
        getCurrentLocation()
    }

    private fun initViewPager() {
        if (getAppLanguage() == "en-US") {
            segmented_control.setSelectedSegment(0)
        } else {
            segmented_control.setSelectedSegment(2)
        }
        segmented_control.setOnSegmentSelectRequestListener {
            if (getAppLanguage() == "en-US") {
                viewPagerMain.currentItem = it.sectionPosition
            } else {
                viewPagerMain.currentItem = 2 - it.sectionPosition

            }
            true
        }

        viewPagerAdapter = MainViewPagerAdapter(childFragmentManager, this.context!!)
        viewPagerMain!!.adapter = viewPagerAdapter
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

                if (getAppLanguage() == "en-US") {
                    segmented_control.setSelectedSegment(currentPosition)
                } else {
                    segmented_control.setSelectedSegment(2 - currentPosition)
                }

            }

        })
    }

    private fun removeObservers() {
        socketViewModel.orderReceivedLiveData.removeObservers(viewLifecycleOwner)

    }
    override fun onDestroyView() {
        super.onDestroyView()
        try {
            removeObservers()
        }catch (e:Exception){

        }
    }



    override fun onDestroy() {
        super.onDestroy()
        instance = null
    }
}
